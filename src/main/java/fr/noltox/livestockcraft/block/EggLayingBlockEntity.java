package fr.noltox.livestockcraft.block;

import fr.noltox.livestockcraft.entity.chicken.ChickenEntity;
import fr.noltox.livestockcraft.registry.ModBlockEntities;
import fr.noltox.livestockcraft.registry.ModEntities;
import fr.noltox.livestockcraft.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Function;

/** Stores one stack per egg type and, like a beehive, saves the occupant while it is out of the world. */
public final class EggLayingBlockEntity extends BlockEntity implements WorldlyContainer {

	private static final int EGG_SLOT = 0;
	private static final int COLD_EGG_SLOT = 1;
	private static final int WARM_EGG_SLOT = 2;
	private static final int SLOT_COUNT = 3;
	private static final int[] OUTPUT_SLOTS = {EGG_SLOT, COLD_EGG_SLOT, WARM_EGG_SLOT};
	private static final int[] NO_SLOTS = {};
	public static final int LAY_INTERVAL = 60;
	private static final int EXIT_RETRY_INTERVAL = 20;
	private static final String HEN_TAG = "Hen";
	private static final String PENDING_EGG_TAG = "PendingEgg";
	private static final String LAY_AT_TAG = "LayAt";

	@SuppressWarnings("PMD.LooseCoupling") // ContainerHelper requires NonNullList for serialization.
	private final NonNullList<ItemStack> eggs = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
	private @Nullable CompoundTag occupant;
	private ItemStack pendingEgg = ItemStack.EMPTY;
	private long layAt;
	private long nextExitAttempt;
	/** A visible hen owns this nest briefly while its laying goal runs. */
	private long visibleVisit = Long.MIN_VALUE;
	private boolean refreshModel;

	public EggLayingBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.EGG_LAYING.get(), pos, state);
	}

	public int getCapacity() {
		return EggLayingBlock.isCoop(getBlockState()) ? EggLayingBlock.COOP_CAPACITY : EggLayingBlock.NEST_CAPACITY;
	}

	public int getEggCount() {
		return eggs.get(EGG_SLOT).getCount() + eggs.get(COLD_EGG_SLOT).getCount() + eggs.get(WARM_EGG_SLOT).getCount();
	}

	public List<ItemStack> getEggs() {
		return eggs.stream().filter(stack -> !stack.isEmpty()).map(ItemStack::copy).toList();
	}

	public boolean isAvailableFor(ItemStack egg) {
		Level level = getLevel();
		return occupant == null && !isRemoved() && eggSlot(egg) >= 0 && getEggCount() < getCapacity()
			&& (level == null || level.getGameTime() > visibleVisit + EXIT_RETRY_INTERVAL);
	}

	public boolean reserveNest(ChickenEntity hen, ItemStack egg, long readyAt) {
		if (!(getLevel() instanceof ServerLevel level) || EggLayingBlock.isCoop(getBlockState())
			|| !isAvailableFor(egg) || !EggLayingBlock.canAccess(level, getBlockPos(), getBlockState(), hen)) {
			return false;
		}
		visibleVisit = readyAt;
		return true;
	}

	public void cancelNestVisit(long readyAt) {
		if (visibleVisit == readyAt) {
			visibleVisit = Long.MIN_VALUE;
		}
	}

	public boolean finishNestVisit(ServerLevel level, ItemStack egg, long readyAt) {
		if (visibleVisit != readyAt || isRemoved() || level.getGameTime() < readyAt) {
			return false;
		}
		cancelNestVisit(readyAt);
		return storeEgg(level, egg);
	}

	public boolean tryEnter(ChickenEntity hen, ItemStack egg) {
		if (!(getLevel() instanceof ServerLevel level) || !level.equals(hen.level()) || !hen.isAlive() || hen.isBaby()
			|| hen.isRooster() || !hen.isTamed() || hen.isPassenger() || hen.isVehicle()
			|| !EggLayingBlock.isCoop(getBlockState()) || !isAvailableFor(egg)
			|| !EggLayingBlock.canAccess(level, getBlockPos(), getBlockState(), hen)) {
			return false;
		}
		CompoundTag data = new CompoundTag();
		if (!hen.save(data)) {
			return false;
		}
		occupant = data;
		pendingEgg = egg.copyWithCount(1);
		layAt = level.getGameTime() + LAY_INTERVAL;
		nextExitAttempt = 0;
		setChanged();
		hen.discard();
		return true;
	}

	static void serverTick(Level level, BlockPos pos, BlockState state, EggLayingBlockEntity nest) {
		if (!(level instanceof ServerLevel server)) {
			return;
		}
		if (nest.refreshModel) {
			nest.refreshModel = false;
			nest.updateModel(server);
		}
		long tick = server.getGameTime();
		if (nest.occupant != null && tick >= nest.layAt && tick >= nest.nextExitAttempt) {
			ChickenEntity hen = nest.recreateOccupant(server);
			if (hen != null) {
				nest.layEgg(server);
				nest.releaseHen(server, state, hen, false);
			}
			nest.nextExitAttempt = tick + EXIT_RETRY_INTERVAL;
		}
	}

	private void layEgg(ServerLevel level) {
		if (storeEgg(level, pendingEgg)) {
			pendingEgg = ItemStack.EMPTY;
		}
	}

	private boolean storeEgg(ServerLevel level, ItemStack egg) {
		int slot = eggSlot(egg);
		if (slot < 0 || getEggCount() >= getCapacity()) {
			return false;
		}
		ItemStack stack = eggs.get(slot);
		if (stack.isEmpty()) {
			eggs.set(slot, egg.copyWithCount(1));
		} else {
			stack.grow(1);
		}
		contentsChanged();
		level.playSound(null, getBlockPos(), SoundEvents.CHICKEN_EGG, SoundSource.NEUTRAL, 1.0F, 1.0F);
		level.gameEvent(GameEvent.ENTITY_PLACE, getBlockPos(), GameEvent.Context.of(getBlockState()));
		return true;
	}

	void releaseOnBreak(ServerLevel level, BlockState oldState) {
		ChickenEntity hen = recreateOccupant(level);
		if (hen != null) {
			releaseHen(level, oldState, hen, true);
		}
	}

	private @Nullable ChickenEntity recreateOccupant(ServerLevel level) {
		CompoundTag data = occupant;
		if (data == null) {
			return null;
		}
		if (data.hasUUID("UUID") && data.getString("id").equals(EntityType.getKey(ModEntities.CHICKEN.get()).toString())
			&& EntityType.loadEntityRecursive(data.copy(), level, Function.identity()) instanceof ChickenEntity hen) {
			return hen;
		}
		clearOccupant();
		return null;
	}

	private void releaseHen(ServerLevel level, BlockState state, ChickenEntity hen, boolean forced) {
		BlockPos pos = getBlockPos();
		Vec3 feet = Vec3.atBottomCenterOf(EggLayingBlock.getEntrance(pos, state));
		if (!EggLayingBlock.canAccess(level, pos, state, hen)) {
			if (!forced) {
				return;
			}
			// A solid replacement can block the old entrance and the space the site occupied.
			feet = BlockPos.findClosestMatch(pos, 2, 2, candidate -> !level.isOutsideBuildHeight(candidate) && level.hasChunkAt(candidate)
					&& EggLayingBlock.isClear(level, Vec3.atBottomCenterOf(candidate), hen))
				.map(Vec3::atBottomCenterOf)
				.orElseGet(() -> Vec3.atBottomCenterOf(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).above()));
		}
		hen.moveTo(feet, hen.getYRot(), 0.0F);
		hen.setDeltaMovement(Vec3.ZERO);
		hen.fallDistance = 0.0F;
		if (pendingEgg.isEmpty()) {
			hen.resetEggTimer();
		}
		if (level.addFreshEntity(hen)) {
			clearOccupant();
		}
	}

	@SuppressWarnings("PMD.NullAssignment") // An empty laying site has no captured hen.
	private void clearOccupant() {
		occupant = null;
		pendingEgg = ItemStack.EMPTY;
		layAt = 0;
		setChanged();
	}

	void collectEggs(Player player) {
		if (isEmpty()) {
			return;
		}
		for (int slot = 0; slot < SLOT_COUNT; slot++) {
			player.getInventory().placeItemBackInInventory(removeItemNoUpdate(slot));
		}
		contentsChanged();
		player.playSound(SoundEvents.ITEM_PICKUP, 0.5F, 1.0F);
	}

	private void contentsChanged() {
		setChanged();
		if (getLevel() instanceof ServerLevel server) {
			updateModel(server);
		}
	}

	private void updateModel(ServerLevel level) {
		BlockState state = getBlockState();
		int amount = getEggCount();
		BlockState updated = EggLayingBlock.isCoop(state)
			? state.setValue(EggLayingBlock.FULL, amount == EggLayingBlock.COOP_CAPACITY)
			: state.setValue(EggLayingBlock.EGGS, amount);
		if (!updated.equals(state)) {
			level.setBlock(getBlockPos(), updated, Block.UPDATE_CLIENTS);
		}
	}

	private static int eggSlot(ItemStack stack) {
		if (stack.is(Items.EGG)) {
			return EGG_SLOT;
		}
		if (stack.is(ModItems.COLD_EGG.get())) {
			return COLD_EGG_SLOT;
		}
		return stack.is(ModItems.WARM_EGG.get()) ? WARM_EGG_SLOT : -1;
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		ContainerHelper.saveAllItems(tag, eggs, false, registries);
		CompoundTag data = occupant;
		if (data != null) {
			tag.put(HEN_TAG, data.copy());
			tag.put(PENDING_EGG_TAG, pendingEgg.saveOptional(registries));
			tag.putLong(LAY_AT_TAG, layAt);
		}
	}

	@Override
	@SuppressWarnings("PMD.NullAssignment") // An absent occupant tag represents an empty laying site.
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		eggs.clear();
		ContainerHelper.loadAllItems(tag, eggs, registries);
		int remaining = getCapacity();
		for (int slot = 0; slot < SLOT_COUNT; slot++) {
			ItemStack stack = eggs.get(slot);
			if (!stack.isEmpty() && eggSlot(stack) == slot) {
				stack.limitSize(remaining);
				remaining -= stack.getCount();
			} else {
				eggs.set(slot, ItemStack.EMPTY);
			}
		}
		occupant = tag.contains(HEN_TAG, Tag.TAG_COMPOUND) ? tag.getCompound(HEN_TAG) : null;
		ItemStack savedEgg = ItemStack.parseOptional(registries, tag.getCompound(PENDING_EGG_TAG));
		pendingEgg = eggSlot(savedEgg) >= 0 ? savedEgg.copyWithCount(1) : ItemStack.EMPTY;
		layAt = tag.getLong(LAY_AT_TAG);
		nextExitAttempt = 0;
		refreshModel = true;
	}

	@Override
	@SuppressWarnings("PMD.MethodReturnsInternalArray")
	public int[] getSlotsForFace(Direction side) {
		return side == Direction.DOWN && EggLayingBlock.isCoop(getBlockState()) ? OUTPUT_SLOTS : NO_SLOTS;
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
		return false;
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
		return side == Direction.DOWN && EggLayingBlock.isCoop(getBlockState());
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return false;
	}

	@Override
	public boolean canTakeItem(Container target, int slot, ItemStack stack) {
		return EggLayingBlock.isCoop(getBlockState());
	}

	@Override
	public int getContainerSize() {
		return SLOT_COUNT;
	}

	@Override
	public int getMaxStackSize() {
		return getCapacity();
	}

	@Override
	public boolean isEmpty() {
		return getEggCount() == 0;
	}

	@Override
	public ItemStack getItem(int slot) {
		return eggs.get(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		ItemStack taken = ContainerHelper.removeItem(eggs, slot, amount);
		if (!taken.isEmpty()) {
			contentsChanged();
		}
		return taken;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return ContainerHelper.takeItem(eggs, slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		// Vanilla hoppers restore the stack through this setter after a failed transfer.
		if (stack.isEmpty() || eggSlot(stack) == slot) {
			int space = getCapacity() - getEggCount() + eggs.get(slot).getCount();
			eggs.set(slot, stack.copyWithCount(Math.min(stack.getCount(), space)));
			contentsChanged();
		}
	}

	@Override
	public boolean stillValid(Player player) {
		return Container.stillValidBlockEntity(this, player);
	}

	@Override
	public void clearContent() {
		eggs.clear();
		contentsChanged();
	}
}
