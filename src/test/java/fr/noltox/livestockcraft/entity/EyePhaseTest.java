package fr.noltox.livestockcraft.entity;

import static fr.noltox.livestockcraft.entity.EyePhase.FULL_CLOSED;
import static fr.noltox.livestockcraft.entity.EyePhase.HALF_CLOSED;
import static fr.noltox.livestockcraft.entity.EyePhase.OPEN;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EyePhaseTest {

	@Test
	void awakeBovineHasOpenEyes() {
		assertEquals(OPEN, EyePhase.of(false, 0, 0, false));
	}

	@Test
	void eyesCloseInTwoStepsWhileLyingDown() {
		assertEquals(OPEN, EyePhase.of(true, 0, 0, false));
		assertEquals(OPEN, EyePhase.of(true, EyePhase.HALF_CLOSED_TICK - 1, 0, false));
		assertEquals(HALF_CLOSED, EyePhase.of(true, EyePhase.HALF_CLOSED_TICK, 0, false));
		assertEquals(HALF_CLOSED, EyePhase.of(true, EyePhase.FULL_CLOSED_TICK - 1, 0, false));
		assertEquals(FULL_CLOSED, EyePhase.of(true, EyePhase.FULL_CLOSED_TICK, 0, false));
	}

	@Test
	void eyesStayClosedForTheWholeSleep() {
		assertEquals(FULL_CLOSED, EyePhase.of(true, 100_000, 0, false));
	}

	@Test
	void eyesOpenInReverseOrderWhileStandingUp() {
		assertEquals(FULL_CLOSED, EyePhase.of(false, 0, 12, false));
		assertEquals(FULL_CLOSED, EyePhase.of(false, 0, 9, false));
		assertEquals(HALF_CLOSED, EyePhase.of(false, 0, 8, false));
		assertEquals(HALF_CLOSED, EyePhase.of(false, 0, 5, false));
		assertEquals(OPEN, EyePhase.of(false, 0, 4, false));
		assertEquals(OPEN, EyePhase.of(false, 0, 1, false));
	}

	@Test
	void panicOrChargeOpensTheEyesAtOnce() {
		assertEquals(OPEN, EyePhase.of(true, 100_000, 0, true));
		assertEquals(OPEN, EyePhase.of(false, 0, 12, true));
	}
}
