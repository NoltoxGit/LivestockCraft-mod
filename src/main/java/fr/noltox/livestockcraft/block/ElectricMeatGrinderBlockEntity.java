package fr.noltox.livestockcraft.block;

import fr.noltox.livestockcraft.recipe.GrindingRecipe;
import fr.noltox.livestockcraft.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block entity of the Electric Meat Grinder: a {@link MeatGrinderBlockEntity} that holds a hopper-fed stack, grinds
 * faster while powered, and pushes each result out of its front face into a container or onto the ground.
 */
public class ElectricMeatGrinderBlockEntity extends MeatGrinderBlockEntity {

	private static final int EJECT_RETRY_TICKS = 8;
	private static final double EJECT_DISTANCE = 0.68;

	private int ejectCooldown;

	public ElectricMeatGrinderBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.ELECTRIC_MEAT_GRINDER.get(), pos, state);
	}

	/** Client-side tick: crumbs of the ground meat spray out of the nozzle while it works. */
	public static void clientTick(Level level, BlockPos pos, BlockState state, ElectricMeatGrinderBlockEntity grinder) {
		if (!state.getValue(MeatGrinderBlock.GRINDING) || (level.getGameTime() & 1L) != 0L) {
			return;
		}
		ItemStack input = grinder.getItem(MeatGrinderProgress.SLOT_INPUT);
		if (input.isEmpty()) {
			return;
		}
		ItemParticleOption particle = grinder.particleOptionFor(input.getItem());
		RandomSource random = level.random;
		Direction facing = state.getValue(MeatGrinderBlock.FACING);
		level.addParticle(
			particle,
			pos.getX() + 0.5 + facing.getStepX() * 0.56 + (random.nextDouble() - 0.5) * 0.1,
			pos.getY() + 0.66 + (random.nextDouble() - 0.5) * 0.1,
			pos.getZ() + 0.5 + facing.getStepZ() * 0.56 + (random.nextDouble() - 0.5) * 0.1,
			facing.getStepX() * 0.05 + (random.nextDouble() - 0.5) * 0.04,
			0.02 + random.nextDouble() * 0.03,
			facing.getStepZ() * 0.05 + (random.nextDouble() - 0.5) * 0.04
		);
	}

	/** Server-side tick: grinds while powered, then pushes the result out of the front face. */
	public static void serverTick(Level level, BlockPos pos, BlockState state, ElectricMeatGrinderBlockEntity grinder) {
		if (!state.getValue(ElectricMeatGrinderBlock.POWERED)) {
			grinder.resetGrindingState(level, pos, state);
			return;
		}
		MeatGrinderBlockEntity.serverTick(level, pos, state, grinder);
		grinder.eject(level, pos, state.getValue(MeatGrinderBlock.FACING));
	}

	// Same as a dropper: into the container in front, else onto the ground. A full container or a solid wall keeps the
	// item in the output slot, which pauses grinding until room appears, so nothing is lost.
	private void eject(Level level, BlockPos pos, Direction facing) {
		ItemStack output = getDisplayedOutput();
		if (output.isEmpty()) {
			ejectCooldown = 0;
			return;
		}
		if (ejectCooldown > 0) {
			ejectCooldown--;
			return;
		}
		BlockPos front = pos.relative(facing);
		Container target = HopperBlockEntity.getContainerAt(level, front);
		boolean ejected = false;
		if (target != null) {
			ejected = HopperBlockEntity.addItem(this, target, output.copy(), facing.getOpposite()).isEmpty();
		} else if (!level.getBlockState(front).isCollisionShapeFullBlock(level, front)) {
			ItemEntity drop = new ItemEntity(
				level,
				pos.getX() + 0.5 + facing.getStepX() * EJECT_DISTANCE,
				pos.getY() + 0.5,
				pos.getZ() + 0.5 + facing.getStepZ() * EJECT_DISTANCE,
				output.copy()
			);
			drop.setDeltaMovement(facing.getStepX() * 0.1, 0.1, facing.getStepZ() * 0.1);
			drop.setDefaultPickUpDelay();
			level.addFreshEntity(drop);
			ejected = true;
		}
		if (ejected) {
			takeOutput();
		} else {
			ejectCooldown = EJECT_RETRY_TICKS;
		}
	}

	@Override
	int grindingTicks(GrindingRecipe recipe) {
		return MeatGrinderProgress.electricTicks(recipe.grindingTime());
	}

	/** The blade turns whenever the grinder is powered, even with nothing to grind. */
	@Override
	public boolean isGrinding() {
		BlockState state = getBlockState();
		return state.hasProperty(ElectricMeatGrinderBlock.POWERED) && state.getValue(ElectricMeatGrinderBlock.POWERED);
	}

	// One hopper-fed stack buffers the meat; the output slot only holds a result that cannot leave yet.
	@Override
	public int getMaxStackSize() {
		return Item.DEFAULT_MAX_STACK_SIZE;
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return slot == MeatGrinderProgress.SLOT_INPUT && canGrind(stack);
	}

	// Meat goes in by hopper or by being thrown on top; a right-click would overwrite the buffered stack.
	@Override
	public boolean canAcceptPlayerInput(ItemStack stack) {
		return false;
	}
}
