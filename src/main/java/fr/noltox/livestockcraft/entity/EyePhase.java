package fr.noltox.livestockcraft.entity;

/**
 * How open a bovine's eyes are, timed on its sleep animations. Pure logic, without Minecraft classes, so it can be
 * unit tested.
 */
public enum EyePhase {
	OPEN,
	HALF_CLOSED,
	FULL_CLOSED;

	/** Ticks of the movement transition before misc.sleep_start plays. */
	private static final int SLEEP_START_TICK = 10;
	/** Sleep tick at which the eyes start to close: the first head keyframe of misc.sleep_start (0.17 s). */
	static final int HALF_CLOSED_TICK = SLEEP_START_TICK + 3;
	/** Sleep tick at which the eyes are closed: the end of misc.sleep_start (0.58 s), when the head rests. */
	static final int FULL_CLOSED_TICK = SLEEP_START_TICK + 12;
	/** Stand-up ticks left (of 12) until which the eyes stay closed: the first body keyframe of misc.sleep_stop (0.21 s). */
	private static final int STAND_UP_HALF_CLOSED = 8;
	/** Stand-up ticks left until which the eyes stay half closed: the head keyframe of misc.sleep_stop (0.42 s). */
	private static final int STAND_UP_OPEN = 4;

	/**
	 * The eye phase of a bovine at this tick.
	 *
	 * @param asleep       whether the bovine sleeps
	 * @param sleepTicks   ticks since it fell asleep
	 * @param standUpTicks ticks left of the stand-up animation, 0 once standing
	 * @param running      whether it panics or charges: the eyes open at once
	 */
	public static EyePhase of(boolean asleep, int sleepTicks, int standUpTicks, boolean running) {
		if (running) {
			return OPEN;
		}
		if (asleep) {
			if (sleepTicks >= FULL_CLOSED_TICK) {
				return FULL_CLOSED;
			}
			return sleepTicks >= HALF_CLOSED_TICK ? HALF_CLOSED : OPEN;
		}
		if (standUpTicks > STAND_UP_HALF_CLOSED) {
			return FULL_CLOSED;
		}
		return standUpTicks > STAND_UP_OPEN ? HALF_CLOSED : OPEN;
	}
}
