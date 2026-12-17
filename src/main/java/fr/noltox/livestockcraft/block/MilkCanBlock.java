package fr.noltox.livestockcraft.block;

import com.mojang.serialization.MapCodec;
import fr.noltox.livestockcraft.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Milk Can: holds up to {@value MilkCanContents#CAPACITY} buckets of one milk. A milk bucket pours one in, an empty
 * bucket draws one out. Everything lives in the block state, so the dropped can keeps its milk like a shulker box.
 */
public class MilkCanBlock extends BaseEntityBlock {

	public static final MapCodec<MilkCanBlock> CODEC = simpleCodec(MilkCanBlock::new);
	public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<MilkType> MILK = EnumProperty.create("milk", MilkType.class);
	public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, MilkCanContents.CAPACITY);

	/** Body and neck of the can. */
	private static final VoxelShape SHAPE = Shapes.or(Block.box(3.0, 0.0, 3.0, 13.0, 12.0, 13.0),
		Block.box(4.0, 12.0, 4.0, 12.0, 18.0, 12.0));

	public MilkCanBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any()
			.setValue(FACING, Direction.NORTH)
			.setValue(MILK, MilkType.EMPTY)
			.setValue(LEVEL, 0));
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.ENTITYBLOCK_ANIMATED;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
		return false;
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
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
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, MILK, LEVEL);
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new MilkCanBlockEntity(pos, state);
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
		InteractionHand hand, BlockHitResult hitResult) {
		MilkType current = state.getValue(MILK);
		int buckets = state.getValue(LEVEL);
		MilkType poured = milkOf(stack);
		if (poured != MilkType.EMPTY) {
			if (!MilkCanContents.canPour(current, buckets, poured)) {
				return ItemInteractionResult.FAIL;
			}
			if (!level.isClientSide) {
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
				level.setBlock(pos, state.setValue(MILK, poured).setValue(LEVEL, buckets + 1), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
				level.gameEvent(player, GameEvent.FLUID_PLACE, pos);
			}
			return ItemInteractionResult.sidedSuccess(level.isClientSide);
		}
		if (stack.is(Items.BUCKET) && buckets > 0) {
			if (!level.isClientSide) {
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(bucketOf(current))));
				level.setBlock(pos, state.setValue(MILK, MilkCanContents.afterDraw(current, buckets)).setValue(LEVEL, buckets - 1),
					Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
				level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
			}
			return ItemInteractionResult.sidedSuccess(level.isClientSide);
		}
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}

	/**
	 * A can placed with milk gets its level after the placement update, without notifying its neighbors: tell the
	 * comparators now, so they read the level at once.
	 */
	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		level.updateNeighbourForOutputSignal(pos, this);
	}

	@Override
	protected boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	@Override
	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
		return MilkCanContents.comparatorSignal(state.getValue(LEVEL));
	}

	/** Milk held by a bucket, {@link MilkType#EMPTY} for anything else. */
	private static MilkType milkOf(ItemStack stack) {
		if (stack.is(Items.MILK_BUCKET)) {
			return MilkType.VANILLA;
		}
		if (stack.is(ModItems.ALPINE_MILK_BUCKET.get())) {
			return MilkType.COLD;
		}
		return stack.is(ModItems.ZEBU_MILK_BUCKET.get()) ? MilkType.WARM : MilkType.EMPTY;
	}

	private static Item bucketOf(MilkType milk) {
		return switch (milk) {
			case COLD -> ModItems.ALPINE_MILK_BUCKET.get();
			case WARM -> ModItems.ZEBU_MILK_BUCKET.get();
			case VANILLA -> Items.MILK_BUCKET;
			case EMPTY -> Items.BUCKET;
		};
	}
}
