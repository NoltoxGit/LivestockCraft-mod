package fr.noltox.livestockcraft.entity;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SleepEyesTest {

	@Test
	void awakeBovineHasOpenEyes() {
		assertFalse(SleepEyes.closed(false, 0, 0, false));
	}

	@Test
	void eyesCloseOnceLyingDown() {
		assertFalse(SleepEyes.closed(true, 0, 0, false));
		assertFalse(SleepEyes.closed(true, SleepEyes.CLOSE_TICK - 1, 0, false));
		assertTrue(SleepEyes.closed(true, SleepEyes.CLOSE_TICK, 0, false));
	}

	@Test
	void eyesStayClosedForTheWholeSleep() {
		assertTrue(SleepEyes.closed(true, 100_000, 0, false));
	}

	@Test
	void eyesOpenWhileStandingUp() {
		assertTrue(SleepEyes.closed(false, 0, 12, false));
		assertTrue(SleepEyes.closed(false, 0, SleepEyes.OPEN_STAND_UP_TICKS + 1, false));
		assertFalse(SleepEyes.closed(false, 0, SleepEyes.OPEN_STAND_UP_TICKS, false));
		assertFalse(SleepEyes.closed(false, 0, 1, false));
	}

	@Test
	void panicOrChargeOpensTheEyesAtOnce() {
		assertFalse(SleepEyes.closed(true, 100_000, 0, true));
		assertFalse(SleepEyes.closed(false, 0, 12, true));
	}
}
