package fr.noltox.livestockcraft.entity.chicken;

import fr.noltox.livestockcraft.entity.SleepSchedule;

/** When roosters may crow. Pure logic, without Minecraft classes, so it can be unit tested. */
final class CrowSchedule {

	/** Roosters pick their moment within this time after sunrise: 1 min. */
	static final int SPREAD_TICKS = 1200;
	/** After this time, a rooster that could not crow waits for the next dawn. */
	static final int MORNING_TICKS = 2400;

	private CrowSchedule() {
	}

	/** Number of the last dawn at {@code dayTime} (the level's day time, which keeps growing day after day). */
	static long dawn(long dayTime) {
		return Math.floorDiv(dayTime - SleepSchedule.NIGHT_END, SleepSchedule.DAY_LENGTH);
	}

	/** Whether a rooster that waits {@code delay} ticks after sunrise may crow now. */
	static boolean isDue(long dayTime, int delay) {
		long sinceDawn = Math.floorMod(dayTime - SleepSchedule.NIGHT_END, SleepSchedule.DAY_LENGTH);
		return sinceDawn >= delay && sinceDawn < MORNING_TICKS;
	}
}
