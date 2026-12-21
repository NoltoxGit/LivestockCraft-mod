package fr.noltox.livestockcraft.block;

import com.mojang.serialization.MapCodec;
import fr.noltox.livestockcraft.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Redstone-powered Meat Grinder. While powered it grinds on its own, like a hopper: meat thrown on top or fed by a
 * hopper is ground and pushed out of the front face, and whatever stands on it takes damage.
 */
public class ElectricMeatGrinderBlock extends MeatGrinderBlock {

	public static final MapCodec<ElectricMeatGrinderBlock> CODEC = simpleCodec(ElectricMeatGrinderBlock::new);
	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

	/** One heart, at most once a second: the invulnerability frames of the victim set the pace. */
	private static final float STEP_DAMAGE = 2.0F;

	// Body, funnel and nozzle of the model, for a grinder facing north; rotated for the other faces below.
	private static final double[][] NORTH_BOXES = {
		{3, 0, 2, 13, 14, 14},
		{4, 14, 5, 12, 16, 13},
		{5.5, 8, 0, 10.5, 13, 2},
	};
	private static final VoxelShape NORTH_SHAPE = shapeOf(Direction.NORTH);
	private static final VoxelShape EAST_SHAPE = shapeOf(Direction.EAST);
	private static final VoxelShape SOUTH_SHAPE = shapeOf(Direction.SOUTH);
	private static final VoxelShape WEST_SHAPE = shapeOf(Direction.WEST);

	public ElectricMeatGrinderBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(POWERED, false));
	}

	private static VoxelShape shapeOf(Direction facing) {
		VoxelShape shape = Shapes.empty();
		for (double[] b : NORTH_BOXES) {
			shape = Shapes.or(shape, switch (facing) {
				case EAST -> Block.box(16 - b[5], b[1], b[0], 16 - b[2], b[4], b[3]);
				case SOUTH -> Block.box(16 - b[3], b[1], 16 - b[5], 16 - b[0], b[4], 16 - b[2]);
				case WEST -> Block.box(b[2], b[1], 16 - b[3], b[5], b[4], 16 - b[0]);
				default -> Block.box(b[0], b[1], b[2], b[3], b[4], b[5]);
			});
		}
		return shape;
	}

	@Override
	protected MapCodec<ElectricMeatGrinderBlock> codec() {
		return CODEC;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return switch (state.getValue(FACING)) {
			case EAST -> EAST_SHAPE;
			case SOUTH -> SOUTH_SHAPE;
			case WEST -> WEST_SHAPE;
			default -> NORTH_SHAPE;
		};
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(POWERED);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = super.getStateForPlacement(context);
		return state == null ? null : state.setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
	}

	@Override
	protected void neighborChanged(
		BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean movedByPiston
	) {
		if (!level.isClientSide) {
			boolean powered = level.hasNeighborSignal(pos);
			if (powered != state.getValue(POWERED)) {
				level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
			}
		}
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new ElectricMeatGrinderBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
		Level level, BlockState state, BlockEntityType<T> type
	) {
		return createTickerHelper(
			type,
			ModBlockEntities.ELECTRIC_MEAT_GRINDER.get(),
			level.isClientSide ? ElectricMeatGrinderBlockEntity::clientTick : ElectricMeatGrinderBlockEntity::serverTick
		);
	}

	// Called on the server and the client for every entity resting on the block, also for items every few ticks, so
	// no per-tick area scan is needed to swallow thrown meat.
	@Override
	public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
		if (level.isClientSide) {
			return;
		}
		if (entity instanceof ItemEntity item) {
			if (level.getBlockEntity(pos) instanceof ElectricMeatGrinderBlockEntity grinder) {
				HopperBlockEntity.addItem(grinder, item);
			}
		} else if (state.getValue(POWERED) && entity instanceof LivingEntity living && living.invulnerableTime <= 0) {
			living.hurt(level.damageSources().cactus(), STEP_DAMAGE);
		}
	}
}
