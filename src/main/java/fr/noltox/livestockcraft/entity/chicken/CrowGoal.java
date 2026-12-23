package fr.noltox.livestockcraft.entity.chicken;

import fr.noltox.livestockcraft.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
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
	/** The sound (about 2.2 s) starts as the head goes up in misc.crow, and ends with it. */
	private static final int SOUND_TICK = ChickenEntity.TRANSITION_TICKS + 12;
	/** Five notes, all within the sound. */
	private static final int NOTE_INTERVAL_TICKS = 10;
	/** Where the notes appear, in blocks ahead of and above the rooster's position: over its raised head. */
	private static final double NOTE_FORWARD = 0.4;
	private static final double NOTE_UP = 1.1;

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
		if (ticks == SOUND_TICK) {
			chicken.playSound(ModSounds.ROOSTER_CROW.get(), VOLUME, 1.0F);
		}
		if (ticks >= SOUND_TICK && (ticks - SOUND_TICK) % NOTE_INTERVAL_TICKS == 0
			&& chicken.level() instanceof ServerLevel server) {
			spawnNote(server);
		}
	}

	private void spawnNote(ServerLevel server) {
		float yaw = chicken.yBodyRot * Mth.DEG_TO_RAD;
		// With a count of 0, the x offset is sent as the x speed, which is the note color.
		server.sendParticles(ParticleTypes.NOTE, chicken.getX() - Mth.sin(yaw) * NOTE_FORWARD, chicken.getY() + NOTE_UP,
			chicken.getZ() + Mth.cos(yaw) * NOTE_FORWARD, 0, chicken.getRandom().nextInt(4) / 24.0, 0.0, 0.0, 1.0);
	}

	@Override
	public void stop() {
		chicken.setCrowing(false);
	}
}
