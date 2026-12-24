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
	/** A lying animal does not move: its next shelter search would scan the same blocks, so it waits longer. */
	private static final int RESTING_RETRY_TICKS = 200;
	private static final double SPEED = 1.15;

	private final DomesticAnimal animal;
	private final int standUpTicks;
	private final BlockPos.MutableBlockPos candidate = new BlockPos.MutableBlockPos();
	private final BlockPos.MutableBlockPos floor = new BlockPos.MutableBlockPos();
	private Optional<Path> route = Optional.empty();
	private long nextSearch;
	private boolean resting;
	private int standingUp;

	public RainShelterGoal(DomesticAnimal animal, int standUpTicks) {
		this.animal = animal;
		this.standUpTicks = standUpTicks;
		setFlags(EnumSet.of(Flag.MOVE));
	}

	@Override
	public boolean canUse() {
		Level level = animal.level();
		long now = level.getGameTime();
		if (now < nextSearch || !level.isRaining() || !animal.onGround() || !canWait()
			|| animal.getRandom().nextInt(reducedTickDelay(START_CHANCE)) != 0) {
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
		resting = route.isEmpty() && !animal.isWakeCooldownActive();
		return route.isPresent() || resting;
	}

	@Override
	public boolean canContinueToUse() {
		if (!canWait()) {
			return false;
		}
		if (resting) {
			return animal.isRestingInRain();
		}
		return standingUp > 0
			|| (animal.level().isRaining() && (!animal.getNavigation().isDone() || isUnderCover()));
	}

	@Override
	public void start() {
		startRoute();
		if (resting) {
			animal.setRestingInRain(true);
		}
	}

	private void startRoute() {
		PathNavigation navigation = animal.getNavigation();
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
		Level level = animal.level();
		if (resting || standingUp > 0) {
			animal.stopActiveNavigation();
		}
		if (resting) {
			if (!level.isRaining()) {
				beginStandingUp();
			} else if (level.getGameTime() >= nextSearch) {
				nextSearch = level.getGameTime() + RESTING_RETRY_TICKS;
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
		animal.setRestingInRain(false);
		resting = false;
		standingUp = standUpTicks;
	}

	@Override
	public void stop() {
		if (resting && animal.isRestingInRain()) {
			animal.setRestingInRain(false);
		}
		resting = false;
		standingUp = 0;
		route = Optional.empty();
		animal.getNavigation().stop();
	}

	private boolean canWait() {
		return !animal.isControlled() && !animal.isInWater() && !animal.isPassenger() && !animal.isLeashed() && !animal.isInLove();
	}

	private boolean canRainHere(Level level) {
		BlockPos head = animal.headBlockPosition(candidate);
		return level.getBiome(head).value().getPrecipitationAt(head) == Biome.Precipitation.RAIN;
	}

	private boolean isUnderCover() {
		return rainHeight(animal.level(), animal.getBlockX(), animal.getBlockZ()) >= animal.getBoundingBox().maxY;
	}

	private static int rainHeight(Level level, int x, int z) {
		return level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
	}

	private Optional<Path> findRoute(Level level) {
		BlockPos origin = animal.blockPosition();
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
		Path path = animal.getNavigation().createPath(targets, 0);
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
		AABB bounds = animal.getBoundingBox();
		double dy = y - animal.getY();
		// Reject low roofs before allocating a translated box for the collision check.
		return bounds.maxY + dy <= roofHeight
			&& level.noCollision(animal, bounds.move(pos.getX() + 0.5 - animal.getX(), dy, pos.getZ() + 0.5 - animal.getZ()));
	}
}
