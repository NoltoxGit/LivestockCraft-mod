package fr.noltox.livestockcraft.entity.bovine;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.Optional;

/**
 * An excited calf now and then runs laps around the nearest adult bovine, its parent most of the time, or sprints
 * about on its own when no adult is near or on a coin flip. The bovine plays the run animation meanwhile.
 */
public final class CalfPlayGoal extends Goal {

	/** Radius of the laps around the adult, in blocks. */
	private static final double LAP_RADIUS = 3.0;
	/** Angle between two points of a lap: about 1.8 blocks apart at the lap radius. */
	private static final float LAP_ANGLE_STEP = 0.6F;
	/** How far an adult may be to be circled, like the vanilla FollowParentGoal search. */
	private static final double ADULT_SEARCH_RANGE = 8.0;
	/** Minimum delay between path attempts when a calf is boxed in or already at its target. */
	private static final int PATH_RETRY_TICKS = 4;

	private final BovineEntity calf;
	private final double speed;
	private final int durationTicks;
	private final int chance;
	private Optional<BovineEntity> adult = Optional.empty();
	private int ticks;
	private int nextPathTick;
	private float angle;
	private float direction;

	/**
	 * Creates the goal.
	 *
	 * @param speed         speed modifier while playing
	 * @param durationTicks length of one play session
	 * @param chance        one chance in this many, per tick, to start playing
	 */
	public CalfPlayGoal(BovineEntity calf, double speed, int durationTicks, int chance) {
		this.calf = calf;
		this.speed = speed;
		this.durationTicks = durationTicks;
		this.chance = chance;
		setFlags(EnumSet.of(Flag.MOVE));
	}

	@Override
	public boolean canUse() {
		return calf.isBaby() && calf.getRandom().nextInt(reducedTickDelay(chance)) == 0;
	}

	@Override
	public boolean canContinueToUse() {
		return ticks < durationTicks && calf.isBaby() && (adult.isEmpty() || adult.get().isAlive());
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		ticks = 0;
		adult = calf.getRandom().nextBoolean() ? findAdult() : Optional.empty();
		adult.ifPresent(circled -> {
			angle = (float) Mth.atan2(calf.getZ() - circled.getZ(), calf.getX() - circled.getX());
			direction = calf.getRandom().nextBoolean() ? 1.0F : -1.0F;
		});
		calf.setPlaying(true);
		moveOn();
	}

	@Override
	public void stop() {
		adult = Optional.empty();
		calf.setPlaying(false);
		calf.getNavigation().stop();
	}

	@Override
	public void tick() {
		ticks++;
		if (ticks >= nextPathTick && calf.getNavigation().isDone()) {
			moveOn();
		}
	}

	private void moveOn() {
		nextPathTick = ticks + PATH_RETRY_TICKS;
		if (adult.isPresent()) {
			BovineEntity circled = adult.get();
			angle += direction * LAP_ANGLE_STEP;
			calf.getNavigation().moveTo(circled.getX() + Mth.cos(angle) * LAP_RADIUS, circled.getY(),
				circled.getZ() + Mth.sin(angle) * LAP_RADIUS, speed);
		} else {
			Vec3 target = DefaultRandomPos.getPos(calf, 10, 4);
			if (target != null) {
				calf.getNavigation().moveTo(target.x, target.y, target.z, speed);
			}
		}
	}

	/** Nearest adult bovine in range, searched once per play session. */
	private Optional<BovineEntity> findAdult() {
		return calf.level().getEntitiesOfClass(BovineEntity.class,
				calf.getBoundingBox().inflate(ADULT_SEARCH_RANGE, 4.0, ADULT_SEARCH_RANGE), bovine -> !bovine.isBaby())
			.stream()
			.min(Comparator.comparingDouble(calf::distanceToSqr));
	}
}
