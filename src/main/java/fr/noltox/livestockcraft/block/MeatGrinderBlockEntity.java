package fr.noltox.livestockcraft.block;

import fr.noltox.livestockcraft.recipe.GrindingRecipe;
import fr.noltox.livestockcraft.registry.ModBlockEntities;
import fr.noltox.livestockcraft.registry.ModRecipes;
import fr.noltox.livestockcraft.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Optional;

/**
 * Block entity backing the 3D Meat Grinder: holds input/output slots, processes {@link GrindingRecipe} items,
 * exposes hopper-friendly {@link WorldlyContainer} faces, and drives the GeckoLib crank animation.
 */
public class MeatGrinderBlockEntity extends BlockEntity implements WorldlyContainer, GeoBlockEntity {

	private static final int[] SLOTS_FOR_UP_AND_SIDES = {MeatGrinderProgress.SLOT_INPUT};
	private static final int[] SLOTS_FOR_DOWN = {MeatGrinderProgress.SLOT_OUTPUT};
	private static final String TAG_PROGRESS = "GrindProgress";
	private static final int SOUND_INTERVAL_TICKS = 15;
	private static final SingleRecipeInput EMPTY_INPUT = new SingleRecipeInput(ItemStack.EMPTY);

	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("grinder.idle");
	private static final RawAnimation CRANK = RawAnimation.begin().thenLoop("grinder.crank");

	private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
	// ContainerHelper requires NonNullList<ItemStack>.
	@SuppressWarnings("PMD.LooseCoupling")
	private final NonNullList<ItemStack> items = NonNullList.withSize(MeatGrinderProgress.SLOT_COUNT, ItemStack.EMPTY);
	private final RecipeManager.CachedCheck<SingleRecipeInput, GrindingRecipe> quickCheck =
		RecipeManager.createCheck(ModRecipes.GRINDING_TYPE.get());

	private int progress;
	private SingleRecipeInput recipeInput = EMPTY_INPUT;
	private @Nullable Item cachedParticleItem;
	private @Nullable ItemParticleOption cachedParticleOption;

	public MeatGrinderBlockEntity(BlockPos pos, BlockState state) {
		this(ModBlockEntities.MEAT_GRINDER.get(), pos, state);
	}

	protected MeatGrinderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	/** Client-side tick: emits meat crumb particles matching the item being ground during the crank animation. */
	public static void clientTick(Level level, BlockPos pos, BlockState state, MeatGrinderBlockEntity grinder) {
		if (!state.getValue(MeatGrinderBlock.GRINDING) || (level.getGameTime() & 1L) != 0L) {
			return;
		}
		ItemStack input = grinder.items.get(MeatGrinderProgress.SLOT_INPUT);
		if (input.isEmpty()) {
			return;
		}
		ItemParticleOption particle = grinder.particleOptionFor(input.getItem());
		RandomSource random = level.random;
		Direction facing = state.getValue(MeatGrinderBlock.FACING);

		double baseX = pos.getX() + 0.5 + facing.getStepX() * 0.34;
		double baseY = pos.getY() + 0.48;
		double baseZ = pos.getZ() + 0.5 + facing.getStepZ() * 0.34;
		for (int i = 0; i < 2; i++) {
			level.addParticle(
				particle,
				baseX + (random.nextDouble() - 0.5) * 0.12,
				baseY + (random.nextDouble() - 0.5) * 0.08,
				baseZ + (random.nextDouble() - 0.5) * 0.12,
				facing.getStepX() * 0.04 + (random.nextDouble() - 0.5) * 0.04,
				0.02 + random.nextDouble() * 0.03,
				facing.getStepZ() * 0.04 + (random.nextDouble() - 0.5) * 0.04
			);
		}
		if ((level.getGameTime() & 3L) == 0L) {
			level.addParticle(
				particle,
				pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.16,
				pos.getY() + 0.90,
				pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.16,
				(random.nextDouble() - 0.5) * 0.02,
				0.03,
				(random.nextDouble() - 0.5) * 0.02
			);
		}
	}

	ItemParticleOption particleOptionFor(Item item) {
		if (cachedParticleOption == null || !item.equals(cachedParticleItem)) {
			cachedParticleItem = item;
			cachedParticleOption = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(item));
		}
		return cachedParticleOption;
	}

	/** Server-side tick: advances grinding when a valid input and room in output are present. */
	public static void serverTick(Level level, BlockPos pos, BlockState state, MeatGrinderBlockEntity grinder) {
		ItemStack input = grinder.items.get(MeatGrinderProgress.SLOT_INPUT);
		// Slots hold one item and recipes yield exactly one, so a full output slot blocks grinding.
		if (input.isEmpty() || !grinder.items.get(MeatGrinderProgress.SLOT_OUTPUT).isEmpty()) {
			grinder.resetGrindingState(level, pos, state);
			return;
		}
		SingleRecipeInput recipeInput = grinder.inputFor(input);
		Optional<RecipeHolder<GrindingRecipe>> match = grinder.quickCheck.getRecipeFor(recipeInput, level);
		if (match.isEmpty()) {
			grinder.resetGrindingState(level, pos, state);
			return;
		}
		GrindingRecipe recipe = match.get().value();

		if (!state.getValue(MeatGrinderBlock.GRINDING)) {
			level.setBlock(pos, state.setValue(MeatGrinderBlock.GRINDING, true), Block.UPDATE_ALL);
		}
		if (grinder.progress % SOUND_INTERVAL_TICKS == 0) {
			level.playSound(null, pos, ModSounds.MEAT_GRINDER_GRIND.get(), SoundSource.BLOCKS,
				0.5F, 0.95F + level.random.nextFloat() * 0.1F);
		}

		grinder.progress++;
		if (grinder.progress >= grinder.grindingTicks(recipe)) {
			grinder.completeOperation(level, pos, input, recipe.assemble(recipeInput, level.registryAccess()));
		} else {
			// Progress must be saved, but only inventory changes affect comparators.
			level.blockEntityChanged(pos);
		}
	}

	/** Ticks one operation takes; the electric grinder overrides it to run faster than the recipe time. */
	int grindingTicks(GrindingRecipe recipe) {
		return recipe.grindingTime();
	}

	// Reuse the slot wrapper, but keep resolving the recipe so datapack reloads take effect.
	private SingleRecipeInput inputFor(ItemStack stack) {
		if (recipeInput.item().isEmpty()) {
			recipeInput = new SingleRecipeInput(stack);
		}
		return recipeInput;
	}

	// The next tick sees the empty input and clears the GRINDING state.
	private void completeOperation(Level level, BlockPos pos, ItemStack input, ItemStack assembled) {
		input.shrink(1);
		if (input.isEmpty()) {
			items.set(MeatGrinderProgress.SLOT_INPUT, ItemStack.EMPTY);
		}
		items.set(MeatGrinderProgress.SLOT_OUTPUT, assembled);
		progress = 0;
		level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4F, 1.1F);
		markDirtyAndSync();
	}

	void resetGrindingState(Level level, BlockPos pos, BlockState state) {
		if (progress != 0) {
			progress = 0;
			level.blockEntityChanged(pos);
		}
		if (state.getValue(MeatGrinderBlock.GRINDING)) {
			level.setBlock(pos, state.setValue(MeatGrinderBlock.GRINDING, false), Block.UPDATE_ALL);
		}
	}

	/** Returns {@code true} if {@code stack} matches any loaded {@link GrindingRecipe}. */
	public boolean canGrind(ItemStack stack) {
		Level currentLevel = getLevel();
		if (currentLevel == null || stack.isEmpty()) {
			return false;
		}
		return quickCheck.getRecipeFor(new SingleRecipeInput(stack), currentLevel).isPresent();
	}

	/** Returns {@code true} if a player can insert one unit of {@code stack} into the input slot. */
	public boolean canAcceptPlayerInput(ItemStack stack) {
		return canPlaceItem(MeatGrinderProgress.SLOT_INPUT, stack);
	}

	/** Inserts one item from {@code stack} into the input slot, shrinking {@code stack} unless in creative mode. */
	public void insertFromPlayer(ItemStack stack, boolean creative) {
		items.set(MeatGrinderProgress.SLOT_INPUT, stack.copyWithCount(1));
		if (!creative) {
			stack.shrink(1);
		}
		markDirtyAndSync();
	}

	/** Extracts and clears the output slot. */
	public ItemStack takeOutput() {
		return takeSlot(MeatGrinderProgress.SLOT_OUTPUT);
	}

	/** Extracts and clears the input slot, resetting any partial progress. */
	public ItemStack takeInput() {
		return takeSlot(MeatGrinderProgress.SLOT_INPUT);
	}

	private ItemStack takeSlot(int slot) {
		ItemStack taken = removeItemNoUpdate(slot);
		if (!taken.isEmpty()) {
			markDirtyAndSync();
		}
		return taken;
	}

	/** Output stack synced to clients for rendering in front of the nozzle. */
	public ItemStack getDisplayedOutput() {
		return items.get(MeatGrinderProgress.SLOT_OUTPUT);
	}

	/** Whether the grinder is currently cranking. */
	public boolean isGrinding() {
		BlockState state = getBlockState();
		return state.hasProperty(MeatGrinderBlock.GRINDING) && state.getValue(MeatGrinderBlock.GRINDING);
	}

	private void markDirtyAndSync() {
		recipeInput = EMPTY_INPUT;
		setChanged();
		Level currentLevel = getLevel();
		if (currentLevel != null && !currentLevel.isClientSide) {
			BlockState state = getBlockState();
			currentLevel.sendBlockUpdated(getBlockPos(), state, state, Block.UPDATE_CLIENTS);
		}
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		ContainerHelper.saveAllItems(tag, items, true, registries);
		tag.putInt(TAG_PROGRESS, progress);
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		recipeInput = EMPTY_INPUT;
		items.clear();
		ContainerHelper.loadAllItems(tag, items, registries);
		progress = Math.max(0, tag.getInt(TAG_PROGRESS));
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		CompoundTag tag = super.getUpdateTag(registries);
		ContainerHelper.saveAllItems(tag, items, true, registries);
		return tag;
	}

	@Override
	public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	// --- WorldlyContainer ---

	// Constant face arrays avoid allocating a new int[] on every hopper transfer attempt.
	@Override
	@SuppressWarnings("PMD.MethodReturnsInternalArray")
	public int[] getSlotsForFace(Direction side) {
		return side == Direction.DOWN ? SLOTS_FOR_DOWN : SLOTS_FOR_UP_AND_SIDES;
	}

	@Override
	public int getMaxStackSize() {
		return MeatGrinderProgress.MAX_SLOT_STACK_SIZE;
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
		return side != Direction.DOWN && canPlaceItem(slot, stack);
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
		return slot == MeatGrinderProgress.SLOT_OUTPUT && side == Direction.DOWN;
	}

	@Override
	public int getContainerSize() {
		return MeatGrinderProgress.SLOT_COUNT;
	}

	@Override
	public boolean isEmpty() {
		return items.get(MeatGrinderProgress.SLOT_INPUT).isEmpty()
			&& items.get(MeatGrinderProgress.SLOT_OUTPUT).isEmpty();
	}

	@Override
	public ItemStack getItem(int slot) {
		return items.get(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		ItemStack removed = ContainerHelper.removeItem(items, slot, amount);
		if (!removed.isEmpty()) {
			if (slot == MeatGrinderProgress.SLOT_INPUT && items.get(slot).isEmpty()) {
				progress = 0;
			}
			markDirtyAndSync();
		}
		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		if (slot == MeatGrinderProgress.SLOT_INPUT) {
			recipeInput = EMPTY_INPUT;
			progress = 0;
		}
		return ContainerHelper.takeItem(items, slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		ItemStack previous = items.get(slot);
		boolean sameKind = !stack.isEmpty() && !previous.isEmpty() && ItemStack.isSameItemSameComponents(previous, stack);
		items.set(slot, stack);
		stack.limitSize(getMaxStackSize(stack));
		if (slot == MeatGrinderProgress.SLOT_INPUT && !sameKind) {
			progress = 0;
		}
		markDirtyAndSync();
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return slot == MeatGrinderProgress.SLOT_INPUT
			&& MeatGrinderProgress.canAcceptInput(items.get(MeatGrinderProgress.SLOT_INPUT).isEmpty(),
				items.get(MeatGrinderProgress.SLOT_OUTPUT).isEmpty())
			&& canGrind(stack);
	}

	@Override
	public boolean stillValid(Player player) {
		return Container.stillValidBlockEntity(this, player);
	}

	@Override
	public void clearContent() {
		items.clear();
		progress = 0;
		markDirtyAndSync();
	}

	// --- GeckoLib ---

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "crank", 2, state ->
			state.setAndContinue(isGrinding() ? CRANK : IDLE)));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return geoCache;
	}
}
