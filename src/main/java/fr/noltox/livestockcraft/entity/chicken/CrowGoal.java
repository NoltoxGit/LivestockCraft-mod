package fr.noltox.livestockcraft.entity.chicken;

import fr.noltox.livestockcraft.registry.ModSounds;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;

import java.util.EnumSet;

/**
 * A rooster crows once at dawn, at a random moment, unless another one nearby already did: a large farm hears a single
 * crow, not a chorus.
 */
final class CrowGoal extends Goal {

	/** Movement transition, then misc.crow (3 s). */
	private static final int DURATION_TICKS = ChickenEntity.TRANSITION_TICKS + 60;
	/** Distance within which one rooster crows for all the others. */
	private static final double SILENCE_RADIUS = 16.0;
	private static final float VOLUME = 1.0F;
	/**
	 * The crow: vanilla chicken clucks, as {tick, pitch in hundredths}, while the head is up in misc.crow.
	 * shortcut: no recorded crow yet; with a real sound file, play it once instead of these notes.
	 */
	private static final int[][] NOTES = {{26, 130}, {31, 150}, {36, 185}, {42, 160}, {46, 120}};

	private final ChickenEntity chicken;
	/** Last dawn this rooster dealt with, by crowing or by leaving it to another one. */
	private long handledDawn = Long.MIN_VALUE;
	/** Dawn {@link #delay} was drawn for. */
	private long plannedDawn = Long.MIN_VALUE;
	private int delay;
	private int ticks;

	CrowGoal(ChickenEntity chicken) {
		this.chicken = chicken;
		setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
	}

	@Override
	public boolean canUse() {
		Level level = chicken.level();
		long dawn = CrowSchedule.dawn(level.getDayTime());
		if (dawn == handledDawn || !chicken.isRooster() || chicken.isBaby()) {
			return false;
		}
		if (dawn != plannedDawn) {
			plannedDawn = dawn;
			delay = chicken.getRandom().nextInt(CrowSchedule.SPREAD_TICKS);
		}
		if (!CrowSchedule.isDue(level.getDayTime(), delay) || !chicken.onGround() || level.dimensionType().hasFixedTime()) {
			return false;
		}
		// Once per rooster and per dawn, so the search stays cheap.
		handledDawn = dawn;
		return level.getEntitiesOfClass(ChickenEntity.class, chicken.getBoundingBox().inflate(SILENCE_RADIUS),
			other -> other.getLastCrowDawn() == dawn).isEmpty();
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
		chicken.setLastCrowDawn(handledDawn);
		chicken.getNavigation().stop();
		chicken.setCrowing(true);
	}

	@Override
	public void tick() {
		ticks++;
		for (int[] note : NOTES) {
			if (note[0] == ticks) {
				chicken.playSound(ModSounds.ROOSTER_CROW.get(), VOLUME, note[1] / 100.0F);
			}
		}
	}

	@Override
	public void stop() {
		chicken.setCrowing(false);
	}
}
