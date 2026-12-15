package fr.noltox.livestockcraft.rodeo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RodeoSessionTest {

	private static int first(int bound) {
		if (bound <= 0) {
			throw new IllegalArgumentException("bound must be positive: " + bound);
		}
		return 0;
	}

	@Test
	void reportedDrainMatchesTheCurrentTickFromTheStartOfTheRide() {
		RodeoSession session = new RodeoSession(50, 1.5, RodeoSessionTest::first);
		for (int tick = 0; tick < 40; tick++) {
			assertEquals(RodeoMath.gripDrainPerTick(tick, 50, 1.5) * RodeoMath.TICKS_PER_SECOND, session.gripDrainPerSec());
			session.tick(RodeoSessionTest::first);
		}
	}

	@Test
	void correctInputRecoversGripIncrementsComboAndAdvancesPrompt() {
		RodeoSession session = new RodeoSession(50, 1.0, RodeoSessionTest::first);
		RodeoPrompt firstPrompt = session.currentPrompt();

		// Drain slightly over a few ticks before answering.
		for (int i = 0; i < 5; i++) {
			assertEquals(RodeoSession.Outcome.NONE, session.tick(RodeoSessionTest::first));
		}
		double gripBefore = session.grip();
		assertTrue(gripBefore < 1.0);

		RodeoSession.Outcome outcome = session.handleInput(firstPrompt, RodeoSessionTest::first);
		assertEquals(RodeoSession.Outcome.HIT, outcome);
		assertEquals(1, session.combo());
		assertEquals(1.0, session.grip(), 1e-9);
		assertNotEquals(firstPrompt, session.currentPrompt());
		assertFalse(session.isFinished());
	}

	@Test
	void graceWindowIgnoresAccidentalRepeatOfClearedPrompt() {
		RodeoSession session = new RodeoSession(50, 1.0, RodeoSessionTest::first);
		RodeoPrompt cleared = session.currentPrompt();
		assertEquals(RodeoSession.Outcome.HIT, session.handleInput(cleared, RodeoSessionTest::first));
		double gripAfterHit = session.grip();

		// Pressing the just-cleared prompt within the 2-tick grace window is ignored.
		assertEquals(RodeoSession.Outcome.NONE, session.handleInput(cleared, RodeoSessionTest::first));
		assertEquals(gripAfterHit, session.grip(), 1e-9);
		assertEquals(1, session.combo());

		// After the grace window expires, pressing the old prompt counts as a wrong key.
		session.tick(RodeoSessionTest::first);
		session.tick(RodeoSessionTest::first);
		assertNotEquals(cleared, session.currentPrompt());
		assertEquals(RodeoSession.Outcome.MISS, session.handleInput(cleared, RodeoSessionTest::first));
		assertEquals(0, session.combo());
		assertTrue(session.grip() < gripAfterHit);
	}

	@Test
	void repeatedWrongInputsBuckRiderOff() {
		RodeoSession session = new RodeoSession(5, 1.0, RodeoSessionTest::first);
		RodeoSession.Outcome last = RodeoSession.Outcome.NONE;
		for (int i = 0; i < 10 && !session.isFinished(); i++) {
			RodeoPrompt wrong = RodeoMath.nextPrompt(session.currentPrompt(), RodeoSessionTest::first);
			last = session.handleInput(wrong, RodeoSessionTest::first);
		}
		assertEquals(RodeoSession.Outcome.BUCKED, last);
		assertTrue(session.isFinished());
		assertEquals(0.0, session.grip(), 1e-9);
		assertEquals(RodeoSession.Outcome.BUCKED, session.tick(RodeoSessionTest::first));
		assertEquals(RodeoSession.Outcome.BUCKED, session.handleInput(session.currentPrompt(), RodeoSessionTest::first));
	}

	@Test
	void repeatedTimeoutsBuckRiderOffAndWilderBovinesBuckFaster() {
		int ticksAt5 = ticksUntilBuckWithoutInput(5);
		int ticksAt100 = ticksUntilBuckWithoutInput(100);
		assertTrue(ticksAt5 > 0);
		assertTrue(ticksAt5 < ticksAt100);
	}

	@Test
	void passiveDrainAloneEventuallyBucksEvenWithoutPromptTimeouts() {
		RodeoSession session = new RodeoSession(5, 1.0, RodeoSessionTest::first);
		runSessionWithPerfectHits(session);
		assertTrue(session.isFinished());
		assertEquals(0.0, session.grip(), 1e-9);
	}

	private static void runSessionWithPerfectHits(RodeoSession session) {
		for (int i = 0; i < 2000 && !session.isFinished(); i++) {
			session.tick(RodeoSessionTest::first);
			if (!session.isFinished() && session.promptRemainingMs() <= RodeoMath.MS_PER_TICK) {
				session.handleInput(session.currentPrompt(), RodeoSessionTest::first);
			}
		}
	}

	private static int ticksUntilBuckWithoutInput(int rate) {
		RodeoSession session = new RodeoSession(rate, 1.0, RodeoSessionTest::first);
		while (!session.isFinished() && session.elapsedTicks() < 2000) {
			session.tick(RodeoSessionTest::first);
		}
		assertTrue(session.isFinished());
		return session.elapsedTicks();
	}
}
