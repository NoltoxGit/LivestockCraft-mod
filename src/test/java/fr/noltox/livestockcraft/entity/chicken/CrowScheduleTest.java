package fr.noltox.livestockcraft.entity.chicken;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CrowScheduleTest {

	private static final long SUNRISE = 23_460L;

	@Test
	void oneMorningIsOneDawnAcrossMidnight() {
		long dawn = CrowSchedule.dawn(SUNRISE);
		assertEquals(dawn, CrowSchedule.dawn(SUNRISE + 1000));
		assertEquals(dawn, CrowSchedule.dawn(24_000L + 22_000));
		assertEquals(dawn - 1, CrowSchedule.dawn(SUNRISE - 1));
		assertEquals(dawn + 1, CrowSchedule.dawn(SUNRISE + 24_000));
	}

	@Test
	void roostersWaitForTheirDelayAndOnlyCrowInTheMorning() {
		assertFalse(CrowSchedule.isDue(SUNRISE - 1, 0));
		assertTrue(CrowSchedule.isDue(SUNRISE, 0));
		assertFalse(CrowSchedule.isDue(SUNRISE + 799, 800));
		// 260 ticks into the next day.
		assertTrue(CrowSchedule.isDue(24_000L + 260, 800));
		assertFalse(CrowSchedule.isDue(24_000L + 6000, 800));
	}
}
