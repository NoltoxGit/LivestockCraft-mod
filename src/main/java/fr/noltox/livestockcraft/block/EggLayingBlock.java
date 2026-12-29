package fr.noltox.livestockcraft.block;

import com.mojang.serialization.MapCodec;
import fr.noltox.livestockcraft.entity.chicken.ChickenEntity;
import fr.noltox.livestockcraft.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** A place for an adult hen to lay one egg. Players collect the stored eggs directly. */
public abstract class EggLayingBlock extends BaseEntityBlock {

	static final int NEST_CAPACITY = 5;
	static final int COOP_CAPACITY = 16;
	public static final IntegerProperty EGGS = IntegerProperty.create("eggs", 0, NEST_CAPACITY);
	public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final BooleanProperty FULL = BooleanProperty.create("full");

	protected EggLayingBlock(Properties properties) {
		super(properties);
	}

	public static boolean isCoop(BlockState state) {
		return state.getBlock() instanceof Coop;
	}

	public static BlockPos getEntrance(BlockPos pos, BlockState state) {
		return isCoop(state) ? pos.relative(state.getValue(FACING)) : pos.above();
	}

	public static boolean canAccess(ServerLevel level, BlockPos pos, BlockState state, ChickenEntity hen) {
		BlockPos entrance = getEntrance(pos, state);
		if (!level.hasChunkAt(entrance)) {
			return false;
		}
		EntityDimensions dimensions = hen.getDimensions(hen.getPose());
		AABB passage = dimensions.makeBoundingBox(Vec3.atBottomCenterOf(entrance));
		if (isCoop(state)) {
			Direction facing = state.getValue(FACING);
			// Check up to the face, so a closed trapdoor against the coop blocks entry too.
			double reach = Math.max(0.0, (1.0 - dimensions.width()) * 0.5 - 1.0E-5);
			passage = passage.expandTowards(-facing.getStepX() * reach, 0.0, -facing.getStepZ() * reach);
		}
		return isClear(level, passage, hen);
	}

	static boolean isClear(ServerLevel level, Vec3 feet, ChickenEntity hen) {
		return isClear(level, hen.getDimensions(hen.getPose()).makeBoundingBox(feet), hen);
	}

	private static boolean isClear(ServerLevel level, AABB passage, ChickenEntity hen) {
		return !level.getBlockCollisions(hen, passage).iterator().hasNext();
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new EggLayingBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
		Level level, BlockState state, BlockEntityType<T> type
	) {
		return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.EGG_LAYING.get(),
			EggLayingBlockEntity::serverTick);
	}

	@Override
	protected InteractionResult useWithoutItem(
		BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit
	) {
		if (level instanceof ServerLevel && level.getBlockEntity(pos) instanceof EggLayingBlockEntity nest) {
			nest.collectEggs(player);
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock())) {
			if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof EggLayingBlockEntity nest) {
				nest.releaseOnBreak(server, state);
				Containers.dropContents(server, pos, nest);
			}
			super.onRemove(state, level, pos, newState, movedByPiston);
		}
	}

	/** The straw mat can be walked on. Its model shows the number of eggs in the bowl. */
	public static final class Nest extends EggLayingBlock {
		private static final MapCodec<Nest> CODEC = simpleCodec(Nest::new);
		private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 2.0, 14.0);
		private static final VoxelShape FILLED_OUTLINE = Block.box(2.0, 0.0, 2.0, 14.0, 4.0, 14.0);

		public Nest(Properties properties) {
			super(properties);
			registerDefaultState(stateDefinition.any().setValue(EGGS, 0));
		}

		@Override
		protected MapCodec<Nest> codec() {
			return CODEC;
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
			builder.add(EGGS);
		}

		@Override
		protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
			return state.getValue(EGGS) > 0 ? FILLED_OUTLINE : SHAPE;
		}

		@Override
		protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
			return SHAPE;
		}

		@Override
		protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
			return pathComputationType == PathComputationType.LAND;
		}
	}

	/** The coop opens toward the placer and exposes its contents to hoppers below. */
	public static final class Coop extends EggLayingBlock {
		private static final MapCodec<Coop> CODEC = simpleCodec(Coop::new);
		// The horizontal faces are not sturdy, so walls and fences leave the coop free-standing.
		private static final VoxelShape SUPPORT_SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

		public Coop(Properties properties) {
			super(properties);
			registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FULL, false));
		}

		@Override
		protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
			return SUPPORT_SHAPE;
		}

		@Override
		protected MapCodec<Coop> codec() {
			return CODEC;
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
			builder.add(FACING, FULL);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext context) {
			return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
		}

		@Override
		protected BlockState rotate(BlockState state, Rotation rotation) {
			return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
		}

		@Override
		protected BlockState mirror(BlockState state, Mirror mirror) {
			return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
		}

		@Override
		protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
			return false;
		}
	}
}
