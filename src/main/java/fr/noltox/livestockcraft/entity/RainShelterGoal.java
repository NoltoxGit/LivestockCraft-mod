package fr.noltox.livestockcraft.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/** Waits under cover in the rain, or lies down outside when no dry spot is reachable. */
public final class RainShelterGoal extends Goal {

	private static final int SEARCH_RADIUS = 8;
	private static final int SEARCH_HEIGHT = 2;
	private static final int START_CHANCE = 20;
	private static final int RETRY_TICKS = 30;
	private static final double SPEED = 1.15;

	private final BovineEntity bovine;
	private final int standUpTicks;
	private final BlockPos.MutableBlockPos candidate = new BlockPos.MutableBlockPos();
	private final BlockPos.MutableBlockPos floor = new BlockPos.MutableBlockPos();
	private Optional<Path> route = Optional.empty();
	private long nextSearch;
	private boolean resting;
	private int standingUp;

	public RainShelterGoal(BovineEntity bovine, int standUpTicks) {
		this.bovine = bovine;
		this.standUpTicks = standUpTicks;
		setFlags(EnumSet.of(Flag.MOVE));
	}

	@Override
	public boolean canUse() {
		Level level = bovine.level();
		long now = level.getGameTime();
		if (!canShelter() || !bovine.onGround() || now < nextSearch
			|| bovine.getRandom().nextInt(reducedTickDelay(START_CHANCE)) != 0) {
			return false;
		}
		// Stagger the searches so a whole herd does not scan and pathfind on the same tick.
		nextSearch = now + RETRY_TICKS;
		if (!canRainHere(level)) {
			return false;
		}
		if (isUnderCover()) {
			return true;
		}
		route = findRoute(level);
		resting = route.isEmpty() && !bovine.isWakeCooldownActive();
		return route.isPresent() || resting;
	}

	@Override
	public boolean canContinueToUse() {
		if (!canWait()) {
			return false;
		}
		if (resting) {
			return bovine.isRestingInRain();
		}
		return standingUp > 0
			|| (bovine.level().isRaining() && (!bovine.getNavigation().isDone() || isUnderCover()));
	}

	@Override
	public void start() {
		startRoute();
		if (resting) {
			bovine.setRestingInRain(true);
		}
	}

	private void startRoute() {
		PathNavigation navigation = bovine.getNavigation();
		if (route.isPresent()) {
			navigation.moveTo(route.get(), SPEED);
			route = Optional.empty();
		} else {
			navigation.stop();
		}
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void tick() {
		Level level = bovine.level();
		// A delayed navigation recompute can restore an old path after stop().
		if ((resting || standingUp > 0) && !bovine.getNavigation().isDone()) {
			bovine.getNavigation().stop();
		}
		if (resting) {
			if (!level.isRaining()) {
				beginStandingUp();
			} else if (level.getGameTime() >= nextSearch) {
				nextSearch = level.getGameTime() + RETRY_TICKS;
				if (!canRainHere(level) || isUnderCover()) {
					beginStandingUp();
				} else {
					route = findRoute(level);
					if (route.isPresent()) {
						beginStandingUp();
					}
				}
			}
		} else if (standingUp > 0 && --standingUp == 0 && level.isRaining()) {
			startRoute();
		}
	}

	private void beginStandingUp() {
		bovine.setRestingInRain(false);
		resting = false;
		standingUp = standUpTicks;
	}

	@Override
	public void stop() {
		if (resting && bovine.isRestingInRain()) {
			bovine.setRestingInRain(false);
		}
		resting = false;
		standingUp = 0;
		route = Optional.empty();
		bovine.getNavigation().stop();
	}

	private boolean canShelter() {
		return bovine.level().isRaining() && canWait();
	}

	private boolean canWait() {
		return !bovine.isInRodeo() && !bovine.isInWater() && !bovine.isPassenger() && !bovine.isLeashed() && !bovine.isInLove();
	}

	private boolean canRainHere(Level level) {
		BlockPos head = candidate.set(bovine.getX(), Math.nextDown(bovine.getBoundingBox().maxY), bovine.getZ());
		return level.getBiome(head).value().getPrecipitationAt(head) == Biome.Precipitation.RAIN;
	}

	private boolean isUnderCover() {
		return rainHeight(bovine.level(), bovine.getBlockX(), bovine.getBlockZ()) >= bovine.getBoundingBox().maxY;
	}

	private static int rainHeight(Level level, int x, int z) {
		return level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
	}

	private Optional<Path> findRoute(Level level) {
		BlockPos origin = bovine.blockPosition();
		Set<BlockPos> targets = new HashSet<>();
		int minY = Math.max(origin.getY() - SEARCH_HEIGHT, level.getMinBuildHeight() + 1);
		int maxY = Math.min(origin.getY() + SEARCH_HEIGHT, level.getMaxBuildHeight() - 1);
		for (BlockPos column : BlockPos.withinManhattan(origin, SEARCH_RADIUS, 0, SEARCH_RADIUS)) {
			int x = column.getX();
			int z = column.getZ();
			if (column.distSqr(origin) > SEARCH_RADIUS * SEARCH_RADIUS
				|| !level.getChunkSource().hasChunk(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z))) {
				continue;
			}
			int roofHeight = rainHeight(level, x, z);
			// A covered standing spot must be below the rain height, and have a floor and room to stand.
			for (int y = minY; y <= maxY && y < roofHeight; y++) {
				candidate.set(x, y, z);
				if (canStandUnderCover(level, candidate, roofHeight)) {
					targets.add(candidate.immutable());
				}
			}
		}
		if (targets.isEmpty()) {
			return Optional.empty();
		}
		// One search for all candidate spots. A partial path can end outside, e.g. at the fence of a closed pen.
		Path path = bovine.getNavigation().createPath(targets, 0);
		return Optional.ofNullable(path).filter(Path::canReach);
	}

	private boolean canStandUnderCover(Level level, BlockPos pos, int roofHeight) {
		floor.setWithOffset(pos, 0, -1, 0);
		if (!level.getFluidState(pos).isEmpty() || !level.getFluidState(floor).isEmpty()) {
			return false;
		}
		double y = WalkNodeEvaluator.getFloorLevel(level, pos);
		if (y <= floor.getY()) {
			return false;
		}
		AABB space = bovine.getBoundingBox().move(pos.getX() + 0.5 - bovine.getX(), y - bovine.getY(),
			pos.getZ() + 0.5 - bovine.getZ());
		return space.maxY <= roofHeight && level.noCollision(bovine, space);
	}
}
