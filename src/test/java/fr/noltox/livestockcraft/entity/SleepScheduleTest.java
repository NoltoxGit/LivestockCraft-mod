package fr.noltox.livestockcraft.entity;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SleepScheduleTest {

	@Test
	void dayIsNotNight() {
		assertFalse(SleepSchedule.isNight(0));
		assertFalse(SleepSchedule.isNight(6_000));
		assertFalse(SleepSchedule.isNight(SleepSchedule.NIGHT_START - 1));
	}

	@Test
	void nightRunsFromNightfallToSunrise() {
		assertTrue(SleepSchedule.isNight(SleepSchedule.NIGHT_START));
		assertTrue(SleepSchedule.isNight(18_000));
		assertTrue(SleepSchedule.isNight(SleepSchedule.NIGHT_END - 1));
		assertFalse(SleepSchedule.isNight(SleepSchedule.NIGHT_END));
	}

	@Test
	void laterDaysFollowTheSameSchedule() {
		long day = SleepSchedule.DAY_LENGTH;
		assertTrue(SleepSchedule.isNight(5 * day + 18_000));
		assertFalse(SleepSchedule.isNight(5 * day + 6_000));
	}

	@Test
	void negativeDayTimeWrapsAround() {
		assertTrue(SleepSchedule.isNight(-6_000));
		assertFalse(SleepSchedule.isNight(-18_000));
	}
}
