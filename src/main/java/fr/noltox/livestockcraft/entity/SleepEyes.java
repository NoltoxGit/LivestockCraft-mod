package fr.noltox.livestockcraft.entity;

/**
 * When an animal's eyes are closed, timed on its sleep animations. Pure logic, without Minecraft classes, so it can be
 * unit tested.
 */
public final class SleepEyes {

	/** Sleep tick at which the eyes close: the end of misc.sleep_start (0.58 s, after the 10-tick transition). */
	static final int CLOSE_TICK = 10 + 12;
	/** Stand-up ticks left (of 12) until which the eyes stay closed: the first body keyframe of misc.sleep_stop. */
	static final int OPEN_STAND_UP_TICKS = 8;

	private SleepEyes() {
	}

	/**
	 * Whether the eyes are closed at this tick.
	 *
	 * @param asleep       whether the animal sleeps
	 * @param sleepTicks   ticks since it fell asleep
	 * @param standUpTicks ticks left of the stand-up animation, 0 once standing
	 * @param running      whether it panics or charges: the eyes open at once
	 */
	public static boolean closed(boolean asleep, int sleepTicks, int standUpTicks, boolean running) {
		if (running) {
			return false;
		}
		return asleep ? sleepTicks >= CLOSE_TICK : standUpTicks > OPEN_STAND_UP_TICKS;
	}
}
