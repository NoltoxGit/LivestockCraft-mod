package fr.noltox.livestockcraft.entity.chicken;

import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** An adult chicken now and then stops to peck at the ground. Cosmetic: the block is left untouched. */
final class PeckGoal extends Goal {

	/** Movement transition, then misc.pecking (0.95 s). */
	private static final int DURATION_TICKS = ChickenEntity.TRANSITION_TICKS + 19;
	/** One chance in this many, per tick, to start pecking while idle: about once every 15 s. */
	private static final int CHANCE = 300;

	private final ChickenEntity chicken;
	private int ticks;

	PeckGoal(ChickenEntity chicken) {
		this.chicken = chicken;
		setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
	}

	@Override
	public boolean canUse() {
		return !chicken.isBaby() && chicken.getRandom().nextInt(reducedTickDelay(CHANCE)) == 0 && chicken.onGround();
	}

	@Override
	public boolean canContinueToUse() {
		return ticks < DURATION_TICKS;
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		ticks = 0;
		chicken.getNavigation().stop();
		chicken.setPecking(true);
	}

	@Override
	public void tick() {
		ticks++;
	}

	@Override
	public void stop() {
		chicken.setPecking(false);
	}
}
