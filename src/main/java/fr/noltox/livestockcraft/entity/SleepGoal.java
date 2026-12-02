package fr.noltox.livestockcraft.entity;

import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * At night a bovine lies down and sleeps until morning, or until it is woken up (fed, hurt, put in love). A woken
 * bovine stays awake for a while, then lies down again if it is still night.
 */
public final class SleepGoal extends Goal {

	private final BovineEntity bovine;
	private final int chance;

	/**
	 * @param chance one chance in this many, per tick, to fall asleep once it is night, so a herd does not lie down
	 *               all at the same tick
	 */
	public SleepGoal(BovineEntity bovine, int chance) {
		this.bovine = bovine;
		this.chance = chance;
		setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
	}

	@Override
	public boolean canUse() {
		return bovine.getRandom().nextInt(reducedTickDelay(chance)) == 0 && canSleep() && bovine.onGround();
	}

	@Override
	public boolean canContinueToUse() {
		return canSleep();
	}

	private boolean canSleep() {
		return bovine.level().isNight() && !bovine.isWakeCooldownActive() && !bovine.isInLove() && !bovine.isInWater()
			&& bovine.getTarget() == null && bovine.getLastHurtByMob() == null;
	}

	@Override
	public void start() {
		bovine.getNavigation().stop();
		bovine.setAsleep(true);
	}

	@Override
	public void stop() {
		bovine.setAsleep(false);
	}
}
