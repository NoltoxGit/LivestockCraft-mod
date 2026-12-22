package fr.noltox.livestockcraft.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;

import java.util.EnumSet;

/**
 * At night an animal lies down and sleeps until morning, or until it is woken up (exposed to rain, fed, hurt,
 * put in love, driven by a rider). It stays still while it gets up, so the stand-up animation plays fully.
 * A woken animal stays awake for a while, then lies down again if it is still night.
 */
public final class SleepGoal extends Goal {

	private static final int SURROUNDINGS_CHECK_TICKS = 10;

	private final DomesticAnimal animal;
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
	 * @param standUpTicks how long a woken animal stays still while it gets up
	 */
	public SleepGoal(DomesticAnimal animal, int chance, int standUpTicks) {
		this.animal = animal;
		this.chance = chance;
		this.standUpTicks = standUpTicks;
		setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
	}

	@Override
	public boolean canUse() {
		return animal.getRandom().nextInt(reducedTickDelay(chance)) == 0 && animal.onGround() && canSleep(true);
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
		Level level = animal.level();
		// Day time, not Level.isNight: that one follows the sky light, which a daytime thunderstorm darkens enough.
		return !level.dimensionType().hasFixedTime() && SleepSchedule.isNight(level.getDayTime())
			&& !animal.isControlled() && !animal.isWakeCooldownActive() && !animal.isInLove() && !animal.isInWater()
			&& !animal.isPassenger() && !isPulledByLeash() && animal.getTarget() == null
			&& animal.getLastHurtByMob() == null && (!checkRain || !isExposedToRain(level));
	}

	private boolean isExposedToRain(Level level) {
		return level.isRaining() && level.isRainingAt(animal.headBlockPosition(head));
	}

	/** Whether the leash is taut enough to drag the animal: it would slide lying down, so it gets up instead. */
	private boolean isPulledByLeash() {
		Entity holder = animal.getLeashHolder();
		return holder != null && animal.distanceTo(holder) > Leashable.LEASH_ELASTIC_DIST;
	}

	@Override
	public void start() {
		animal.getNavigation().stop();
		animal.setAsleep(true);
		lying = true;
		standingUp = 0;
	}

	@Override
	public void tick() {
		if (lying) {
			animal.stopActiveNavigation();
			// Spread disturbance (rider) and rain exposure checks across the herd while asleep.
			boolean checkSurroundings = (animal.tickCount + animal.getId()) % SURROUNDINGS_CHECK_TICKS == 0;
			if (checkSurroundings && animal.isDisturbed()) {
				animal.wakeUp();
			}
			// Morning, or woken up by the animal itself (fed, hurt, a rider): asleep is then already false.
			if (!animal.isAsleep() || !canSleep(checkSurroundings)) {
				animal.setAsleep(false);
				lying = false;
				standingUp = standUpTicks;
			}
		} else {
			standingUp--;
		}
	}

	/** Also called when a more urgent goal (panic, charge) takes over: the animal then gets up at once. */
	@Override
	public void stop() {
		animal.setAsleep(false);
		lying = false;
		standingUp = 0;
	}
}
