package fr.noltox.livestockcraft.entity;

/**
 * When animals may sleep, from the time of day only: weather does not matter, so a thunderstorm darkening the sky at
 * noon does not put the herd to bed. Pure logic, without Minecraft classes, so it can be unit tested.
 */
public final class SleepSchedule {

	/** Ticks in one Minecraft day. */
	public static final long DAY_LENGTH = 24_000L;
	/** Nightfall: the time from which a player may sleep in a bed in clear weather. */
	static final long NIGHT_START = 12_542L;
	/** Sunrise: the time until which a player may sleep in a bed in clear weather. */
	public static final long NIGHT_END = 23_460L;

	private SleepSchedule() {
	}

	/** Whether {@code dayTime} (the level's day time, which keeps growing day after day) is between nightfall and sunrise. */
	public static boolean isNight(long dayTime) {
		long time = Math.floorMod(dayTime, DAY_LENGTH);
		return time >= NIGHT_START && time < NIGHT_END;
	}
}
