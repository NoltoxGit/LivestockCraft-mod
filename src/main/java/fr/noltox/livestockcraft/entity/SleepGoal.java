package fr.noltox.livestockcraft.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;

import java.util.EnumSet;

/**
 * At night a bovine lies down and sleeps until morning, or until it is woken up (exposed to rain, fed, hurt,
 * put in love, driven by a rider). It stays still while it gets up, so the stand-up animation plays fully.
 * A woken bovine stays awake for a while, then lies down again if it is still night.
 */
public final class SleepGoal extends Goal {

	private static final int SURROUNDINGS_CHECK_TICKS = 10;

	private final BovineEntity bovine;
	private final int chance;
	private final int standUpTicks;
	private final BlockPos.MutableBlockPos head = new BlockPos.MutableBlockPos();
	/** True from falling asleep until waking up. */
	private boolean lying;
	/** Ticks left to get up once awake. */
	private int standingUp;

	/**
	 * @param chance       one chance in this many, per tick, to fall asleep once it is night, so a herd does not lie
	 *                     down all at the same tick
	 * @param standUpTicks how long a woken bovine stays still while it gets up
	 */
	public SleepGoal(BovineEntity bovine, int chance, int standUpTicks) {
		this.bovine = bovine;
		this.chance = chance;
		this.standUpTicks = standUpTicks;
		setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
	}

	@Override
	public boolean canUse() {
		return bovine.getRandom().nextInt(reducedTickDelay(chance)) == 0 && bovine.onGround() && canSleep(true);
	}

	@Override
	public boolean canContinueToUse() {
		return lying || standingUp > 0;
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	private boolean canSleep(boolean checkRain) {
		Level level = bovine.level();
		// Day time, not Level.isNight: that one follows the sky light, which a daytime thunderstorm darkens enough.
		return !level.dimensionType().hasFixedTime() && SleepSchedule.isNight(level.getDayTime())
			&& !bovine.isInRodeo() && !bovine.isWakeCooldownActive() && !bovine.isInLove() && !bovine.isInWater()
			&& !bovine.isPassenger() && !isPulledByLeash() && bovine.getTarget() == null
			&& bovine.getLastHurtByMob() == null && (!checkRain || !isExposedToRain(level));
	}

	private boolean isExposedToRain(Level level) {
		return level.isRaining()
			&& level.isRainingAt(head.set(bovine.getX(), Math.nextDown(bovine.getBoundingBox().maxY), bovine.getZ()));
	}

	/** Whether the leash is taut enough to drag the bovine: it would slide lying down, so it gets up instead. */
	private boolean isPulledByLeash() {
		Entity holder = bovine.getLeashHolder();
		return holder != null && bovine.distanceTo(holder) > Leashable.LEASH_ELASTIC_DIST;
	}

	@Override
	public void start() {
		bovine.getNavigation().stop();
		bovine.setAsleep(true);
		lying = true;
		standingUp = 0;
	}

	@Override
	public void tick() {
		if (lying) {
			// A lying bovine does not move, even if a path was left over from before it lay down.
			if (!bovine.getNavigation().isDone()) {
				bovine.getNavigation().stop();
			}
			// Spread player scans and rain exposure checks across the herd while asleep.
			boolean checkSurroundings = (bovine.tickCount + bovine.getId()) % SURROUNDINGS_CHECK_TICKS == 0;
			if (checkSurroundings && HerdGoal.findMount(bovine).isPresent()) {
				bovine.wakeUp();
			}
			// Morning, or woken up by the bovine itself (fed, hurt, a rider): asleep is then already false.
			if (!bovine.isAsleep() || !canSleep(checkSurroundings)) {
				bovine.setAsleep(false);
				lying = false;
				standingUp = standUpTicks;
			}
		} else {
			standingUp--;
		}
	}

	/** Also called when a more urgent goal (panic, charge) takes over: the bovine then gets up at once. */
	@Override
	public void stop() {
		bovine.setAsleep(false);
		lying = false;
		standingUp = 0;
	}
}
