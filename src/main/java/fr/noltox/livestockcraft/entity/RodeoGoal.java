package fr.noltox.livestockcraft.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Takes full control of a bovine during a rodeo ride: stops its normal AI and makes it buck, spin, and hop
 * within a compact arena around where the ride began.
 */
public final class RodeoGoal extends Goal {

	private static final double ANCHOR_RADIUS = 6.0;
	private static final int INITIAL_BUCK_CADENCE = 14;
	private static final int MIN_BUCK_CADENCE = 8;

	private final BovineEntity bovine;
	private double startX;
	private double startZ;
	private int buckCooldown;
	private int ticks;

	public RodeoGoal(BovineEntity bovine) {
		this.bovine = bovine;
		setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.TARGET));
	}

	@Override
	public boolean canUse() {
		return bovine.isInRodeo();
	}

	@Override
	public boolean canContinueToUse() {
		return bovine.isInRodeo();
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		startX = bovine.getX();
		startZ = bovine.getZ();
		buckCooldown = 2;
		ticks = 0;
		bovine.getNavigation().stop();
		bovine.setTarget(null);
	}

	@Override
	public void stop() {
		bovine.getNavigation().stop();
	}

	@Override
	public void tick() {
		ticks++;
		if (!bovine.getNavigation().isDone()) {
			bovine.getNavigation().stop();
		}
		if (--buckCooldown <= 0) {
			performBuck(false);
			int cadence = Math.max(MIN_BUCK_CADENCE, INITIAL_BUCK_CADENCE - ticks / 80);
			buckCooldown = cadence + bovine.getRandom().nextInt(3);
		}
		bovine.yHeadRot = bovine.yBodyRot;
	}

	/** Triggers an immediate sharp jolt when the rider misses or times out a QTE prompt. */
	public void triggerJolt() {
		performBuck(true);
		buckCooldown = Math.max(buckCooldown, 5);
		if (bovine.level() instanceof ServerLevel server) {
			server.sendParticles(ParticleTypes.ANGRY_VILLAGER,
				bovine.getX(), bovine.getY() + 1.3, bovine.getZ(), 4, 0.35, 0.25, 0.35, 0.02);
		}
	}

	private void performBuck(boolean strong) {
		RandomSource random = bovine.getRandom();
		double dx = startX - bovine.getX();
		double dz = startZ - bovine.getZ();
		double distSq = dx * dx + dz * dz;
		float yaw;
		if (distSq > ANCHOR_RADIUS * ANCHOR_RADIUS) {
			float towardAnchor = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
			yaw = towardAnchor + (random.nextFloat() - 0.5F) * 70.0F;
		} else {
			float turn = (random.nextBoolean() ? 1.0F : -1.0F) * (50.0F + random.nextFloat() * 75.0F);
			yaw = bovine.getYRot() + turn;
		}
		bovine.setYRot(yaw);
		bovine.yBodyRot = yaw;
		bovine.yHeadRot = yaw;

		if (bovine.onGround()) {
			float rad = yaw * Mth.DEG_TO_RAD;
			double speed = (strong ? 0.28 : 0.18) + random.nextDouble() * 0.10;
			double up = (strong ? 0.38 : 0.28) + random.nextDouble() * 0.06;
			Vec3 current = bovine.getDeltaMovement();
			bovine.setDeltaMovement(-Mth.sin(rad) * speed, Math.max(current.y, up), Mth.cos(rad) * speed);
			bovine.hasImpulse = true;
		}
	}
}
