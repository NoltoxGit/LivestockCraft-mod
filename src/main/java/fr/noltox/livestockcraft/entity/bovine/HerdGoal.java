package fr.noltox.livestockcraft.entity.bovine;

import fr.noltox.livestockcraft.entity.SleepGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.Optional;

/**
 * A tamed bovine in front of a mounted player runs ahead in the direction the mount moves, so a rider can drive a
 * herd like a cowboy. Any ridden living entity counts (horses, camels, modded mounts); boats and minecarts do not.
 */
public final class HerdGoal extends Goal {

	/** Minimum time between player scans while waiting for a rider. */
	private static final int SEARCH_INTERVAL_TICKS = 4;
	/** Ticks the bovine keeps running after the rider stopped pushing it: covers jumps and short stops. */
	private static final int GRACE_TICKS = 10;
	/** A new path every this many ticks, so the bovine follows the rider's turns. */
	private static final int REPATH_TICKS = 10;
	/** How far ahead each path goes, in blocks. */
	private static final int RUN_DISTANCE = 8;
	/** Spread around the rider's direction, in radians: the herd fans out a little instead of running in a line. */
	private static final double SPREAD = Math.PI / 6;

	private final BovineEntity bovine;
	private final double speed;
	private Optional<LivingEntity> mount = Optional.empty();
	private long nextSearch;
	private double dirX;
	private double dirZ;
	private int lostTicks;
	private int repathTicks;

	/** @param speed speed modifier while herded */
	public HerdGoal(BovineEntity bovine, double speed) {
		this.bovine = bovine;
		this.speed = speed;
		setFlags(EnumSet.of(Flag.MOVE));
	}

	/** The mount of a rider driving this bovine, if any. Also wakes a sleeping bovine up, see {@link SleepGoal}. */
	static Optional<LivingEntity> findMount(BovineEntity bovine) {
		if (!bovine.isTamed() || bovine.isInRodeo()) {
			return Optional.empty();
		}
		// The few players of the level, not an entity search: this runs for every tamed bovine.
		for (Player player : bovine.level().players()) {
			if (player.getVehicle() instanceof LivingEntity ridden && player.equals(ridden.getControllingPassenger())
				&& pushes(bovine, ridden, HerdReach.PUSH_RADIUS)) {
				return Optional.of(ridden);
			}
		}
		return Optional.empty();
	}

	/** Server side, the mount of a player moves by the client's packets: its known movement is the real one. */
	private static boolean pushes(BovineEntity bovine, LivingEntity ridden, double radius) {
		Vec3 move = ridden.getKnownMovement();
		return HerdReach.isPushed(bovine.getX() - ridden.getX(), bovine.getY() - ridden.getY(),
			bovine.getZ() - ridden.getZ(), move.x, move.z, radius);
	}

	@Override
	public boolean canUse() {
		long now = bovine.level().getGameTime();
		if (now < nextSearch) {
			return false;
		}
		nextSearch = now + SEARCH_INTERVAL_TICKS;
		mount = findMount(bovine);
		return mount.isPresent();
	}

	@Override
	public boolean canContinueToUse() {
		return lostTicks < GRACE_TICKS && bovine.isTamed()
			&& mount.filter(ridden -> ridden.isAlive() && ridden.getControllingPassenger() instanceof Player).isPresent();
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		lostTicks = 0;
		mount.ifPresent(this::aim);
		bovine.setHerded(true);
		moveOn();
	}

	@Override
	public void stop() {
		mount = Optional.empty();
		bovine.setHerded(false);
		bovine.getNavigation().stop();
	}

	@Override
	public void tick() {
		if (mount.isPresent() && pushes(bovine, mount.get(), HerdReach.KEEP_RADIUS)) {
			lostTicks = 0;
			aim(mount.get());
		} else {
			lostTicks++;
		}
		// On a timer only: a bovine blocked by a fence would otherwise search a path every tick.
		if (++repathTicks >= REPATH_TICKS) {
			moveOn();
		}
	}

	/** Runs the way the mount moves; only called while it moves, and kept while the rider pauses. */
	private void aim(LivingEntity ridden) {
		Vec3 move = ridden.getKnownMovement();
		double length = Math.sqrt(move.x * move.x + move.z * move.z);
		dirX = move.x / length;
		dirZ = move.z / length;
	}

	private void moveOn() {
		repathTicks = 0;
		Vec3 ahead = new Vec3(bovine.getX() + dirX * RUN_DISTANCE, bovine.getY(), bovine.getZ() + dirZ * RUN_DISTANCE);
		Vec3 target = DefaultRandomPos.getPosTowards(bovine, RUN_DISTANCE, 4, ahead, SPREAD);
		if (target != null) {
			bovine.getNavigation().moveTo(target.x, target.y, target.z, speed);
		}
	}
}
