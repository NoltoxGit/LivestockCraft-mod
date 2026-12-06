package fr.noltox.livestockcraft.entity;

import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * At night a bovine lies down and sleeps until morning, or until it is woken up (fed, hurt, put in love). Once awake
 * it stays still while it gets up, so the stand-up animation plays fully, then the goal ends. A woken bovine stays
 * awake for a while, then lies down again if it is still night.
 */
public final class SleepGoal extends Goal {

	private final BovineEntity bovine;
	private final int chance;
	private final int standUpTicks;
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
		return bovine.getRandom().nextInt(reducedTickDelay(chance)) == 0 && canSleep() && bovine.onGround();
	}

	@Override
	public boolean canContinueToUse() {
		return lying || standingUp > 0;
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	private boolean canSleep() {
		return bovine.level().isNight() && !bovine.isWakeCooldownActive() && !bovine.isInLove() && !bovine.isInWater()
			&& bovine.getTarget() == null && bovine.getLastHurtByMob() == null;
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
			// A goal without flags (following the parent) may still have started a path: a lying bovine does not move.
			if (!bovine.getNavigation().isDone()) {
				bovine.getNavigation().stop();
			}
			// Morning, or woken up by the bovine itself (fed, hurt): asleep is then already false.
			if (!bovine.isAsleep() || !canSleep()) {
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
