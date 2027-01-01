package fr.noltox.livestockcraft.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Connected sections share one surface. No block entity or continuous ticking is needed. */
public final class PigTroughBlock extends Block {

	public static final MapCodec<PigTroughBlock> CODEC = simpleCodec(PigTroughBlock::new);
	public static final int CAPACITY = PigTroughContents.CAPACITY;
	public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, CAPACITY);
	public static final Map<Direction, BooleanProperty> SIDES = Collections.unmodifiableMap(new EnumMap<>(Map.of(
		Direction.NORTH, BlockStateProperties.NORTH, Direction.EAST, BlockStateProperties.EAST,
		Direction.SOUTH, BlockStateProperties.SOUTH, Direction.WEST, BlockStateProperties.WEST)));
	private static final BooleanProperty EXTRA = BooleanProperty.create("extra");
	private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 9, 16);
	/** As tall as a fence, so animals drink beside the trough instead of standing in it or jumping out of a pen from it. */
	private static final VoxelShape MOB_COLLISION = Block.box(0, 0, 0, 16, 24, 16);

	public PigTroughBlock(Properties properties) {
		super(properties);
		BlockState state = stateDefinition.any().setValue(LEVEL, 0).setValue(EXTRA, false);
		for (BooleanProperty side : SIDES.values()) {
			state = state.setValue(side, false);
		}
		registerDefaultState(state);
	}

	@Override
	protected MapCodec<PigTroughBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LEVEL, EXTRA, BlockStateProperties.NORTH, BlockStateProperties.EAST, BlockStateProperties.SOUTH,
			BlockStateProperties.WEST);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	/** Without an entity, it is the path finder asking: it must see the same height as the animals. */
	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return context instanceof EntityCollisionContext entityContext && entityContext.getEntity() != null
				&& !(entityContext.getEntity() instanceof Mob)
			? SHAPE
			: MOB_COLLISION;
	}

	@Override
	protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
		return SHAPE;
	}

	@Override
	protected boolean isPathfindable(BlockState state, PathComputationType type) {
		return false;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = defaultBlockState();
		for (var side : SIDES.entrySet()) {
			BlockPos neighbor = context.getClickedPos().relative(side.getKey());
			state = state.setValue(side.getValue(), context.getLevel().getBlockState(neighbor).is(this));
		}
		return state;
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		BlockState rotated = state;
		for (var side : SIDES.entrySet()) {
			rotated = rotated.setValue(SIDES.get(rotation.rotate(side.getKey())), state.getValue(side.getValue()));
		}
		return rotated;
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		BlockState mirrored = state;
		for (var side : SIDES.entrySet()) {
			mirrored = mirrored.setValue(SIDES.get(mirror.mirror(side.getKey())), state.getValue(side.getValue()));
		}
		return mirrored;
	}

	@Override
	protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
		BlockPos pos, BlockPos neighborPos) {
		BooleanProperty side = SIDES.get(direction);
		if (side != null && state.getValue(side) != neighbor.is(this)) {
			// Wait for both sides of the connection to settle before redistributing milk.
			if (!level.isClientSide()) {
				level.scheduleTick(pos, this, 1);
			}
			return state.setValue(side, neighbor.is(this));
		}
		return state;
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		balance(level, pos, null, null);
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
		InteractionHand hand, BlockHitResult hit) {
		if (!stack.is(Items.MILK_BUCKET)) {
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}
		if (level instanceof ServerLevel server) {
			balance(server, pos, player, hand);
		}
		return ItemInteractionResult.sidedSuccess(level.isClientSide);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!player.getMainHandItem().isEmpty()) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel server) {
			balance(server, pos, player, null);
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	private void balance(ServerLevel level, BlockPos pos, @Nullable Player player, @Nullable InteractionHand hand) {
		List<BlockPos> sections = connectedSections(level, pos);
		if (sections.isEmpty()) {
			if (player != null) {
				player.displayClientMessage(Component.translatable("message.livestockcraft.pig_trough.unloaded"), true);
			}
			return;
		}
		PigTroughContents contents = read(level, sections);
		if (player != null && hand != null && contents.buckets() < contents.capacity()) {
			contents = contents.pour();
			player.setItemInHand(hand, ItemUtils.createFilledResult(player.getItemInHand(hand), player, new ItemStack(Items.BUCKET)));
			level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
			level.gameEvent(player, GameEvent.FLUID_PLACE, pos);
		}
		write(level, sections, contents);
		if (player != null) {
			player.displayClientMessage(Component.translatable("message.livestockcraft.pig_trough.fill",
				contents.buckets(), contents.capacity()), true);
		}
	}

	/** Whether this section holds milk. A connected one may hold some while this one is empty. */
	public static boolean hasMilk(BlockState state) {
		return state.getBlock() instanceof PigTroughBlock && (state.getValue(LEVEL) > 0 || state.getValue(EXTRA));
	}

	/** An animal drinks one bucket of the connected trough. Returns false if it is empty or partly unloaded. */
	public static boolean drink(ServerLevel level, BlockPos pos) {
		if (!(level.getBlockState(pos).getBlock() instanceof PigTroughBlock trough)) {
			return false;
		}
		List<BlockPos> sections = trough.connectedSections(level, pos);
		PigTroughContents contents = read(level, sections);
		if (contents.buckets() == 0) {
			return false;
		}
		write(level, sections, contents.drink());
		return true;
	}

	private static PigTroughContents read(ServerLevel level, List<BlockPos> sections) {
		int buckets = 0;
		for (BlockPos section : sections) {
			BlockState state = level.getBlockState(section);
			buckets += Math.min(CAPACITY, state.getValue(LEVEL) + (state.getValue(EXTRA) ? 1 : 0));
		}
		return new PigTroughContents(sections.size(), buckets);
	}

	private static void write(ServerLevel level, List<BlockPos> sections, PigTroughContents contents) {
		// Stable ordering keeps each section's share independent of the clicked end.
		Collections.sort(sections);
		for (int i = 0; i < sections.size(); i++) {
			BlockPos section = sections.get(i);
			BlockState state = level.getBlockState(section);
			BlockState next = state.setValue(LEVEL, contents.level()).setValue(EXTRA, contents.hasExtra(i));
			if (!next.equals(state)) {
				level.setBlock(section, next, Block.UPDATE_CLIENTS);
			}
		}
	}

	/** Traverse each section once, including loops. Never charge for a partial network across an unloaded chunk. */
	private List<BlockPos> connectedSections(ServerLevel level, BlockPos start) {
		List<BlockPos> sections = new ArrayList<>();
		Set<BlockPos> seen = new HashSet<>();
		sections.add(start);
		seen.add(start);
		int cursor = 0;
		while (cursor < sections.size()) {
			BlockPos pos = sections.get(cursor++);
			BlockState state = level.getBlockState(pos);
			for (var side : SIDES.entrySet()) {
				BlockPos neighbor = pos.relative(side.getKey());
				if (!level.hasChunkAt(neighbor)) {
					if (state.getValue(side.getValue())) {
						sections.clear();
						return sections;
					}
				} else if (level.getBlockState(neighbor).is(this) && seen.add(neighbor)) {
					sections.add(neighbor);
				}
			}
		}
		return sections;
	}
}
