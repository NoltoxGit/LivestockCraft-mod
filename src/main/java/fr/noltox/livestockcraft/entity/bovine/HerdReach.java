package fr.noltox.livestockcraft.entity.bovine;

/**
 * Which bovines a mounted player drives, for {@link HerdGoal}. Pure logic, without Minecraft classes, so it can be
 * unit tested.
 */
public final class HerdReach {

	/** Distance at which a moving rider starts pushing a bovine, in blocks. */
	static final double PUSH_RADIUS = 10.0;
	/** A pushed bovine keeps running until the rider is this far, so it does not stutter at the edge of the radius. */
	static final double KEEP_RADIUS = 12.0;
	/** Height difference above which the rider is on another level (a bridge, a cliff) and pushes nothing. */
	static final double MAX_HEIGHT = 2.0;
	/** Horizontal mount speed, in blocks per tick, below which the rider counts as standing still. */
	static final double MIN_SPEED = 0.05;
	/** How far behind the mount's center a bovine still counts as beside it: about half a horse's length. */
	static final double FLANK = 1.0;

	private HerdReach() {
	}

	/**
	 * Whether a bovine at this offset from the mount is within the radius, at about the same height, and ahead of or
	 * beside a mount that moves. Bovines behind the rider are left alone, or they would overtake it.
	 *
	 * @param dx     bovine X minus mount X
	 * @param dy     bovine Y minus mount Y
	 * @param dz     bovine Z minus mount Z
	 * @param moveX  mount movement along X, in blocks per tick
	 * @param moveZ  mount movement along Z, in blocks per tick
	 * @param radius horizontal reach of the rider
	 */
	static boolean isPushed(double dx, double dy, double dz, double moveX, double moveZ, double radius) {
		if (Math.abs(dy) <= MAX_HEIGHT && dx * dx + dz * dz <= radius * radius) {
			double speed = Math.sqrt(moveX * moveX + moveZ * moveZ);
			return speed > MIN_SPEED && dx * moveX + dz * moveZ >= -FLANK * speed;
		}
		return false;
	}
}
