package fr.noltox.livestockcraft.rodeo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RodeoMathTest {

	@Test
	void wildnessDecreasesWithDomesticationAndClamps() {
		assertEquals(1.0, RodeoMath.wildness(5), 1e-9);
		assertEquals(1.0, RodeoMath.wildness(0), 1e-9);
		assertEquals((100.0 - 50.0) / 95.0, RodeoMath.wildness(50), 1e-9);
		assertEquals(0.0, RodeoMath.wildness(100), 1e-9);
		assertEquals(0.0, RodeoMath.wildness(120), 1e-9);
	}

	@Test
	void promptWindowShrinksExponentiallyAndScalesWithDomesticationAndDifficulty() {
		int start5 = RodeoMath.promptWindowTicks(0, 5, 1.0);
		int mid5 = RodeoMath.promptWindowTicks(200, 5, 1.0);
		int late5 = RodeoMath.promptWindowTicks(1200, 5, 1.0);

		assertTrue(start5 > mid5);
		assertTrue(mid5 >= late5);
		assertTrue(late5 >= RodeoMath.MIN_PROMPT_TICKS);

		int start50 = RodeoMath.promptWindowTicks(0, 50, 1.0);
		int start100 = RodeoMath.promptWindowTicks(0, 100, 1.0);
		assertTrue(start5 < start50);
		assertTrue(start50 < start100);

		int harder = RodeoMath.promptWindowTicks(100, 50, 2.0);
		int easier = RodeoMath.promptWindowTicks(100, 50, 0.5);
		assertTrue(harder < easier);
	}

	@Test
	void gripDrainGrowsExponentiallyAndIsHarsherAtLowerDomestication() {
		double t0 = RodeoMath.gripDrainPerTick(0, 50, 1.0);
		double t10 = RodeoMath.gripDrainPerTick(200, 50, 1.0);
		double t20 = RodeoMath.gripDrainPerTick(400, 50, 1.0);
		assertTrue(t0 < t10);
		assertTrue(t10 < t20);

		double drain5 = RodeoMath.gripDrainPerTick(100, 5, 1.0);
		double drain50 = RodeoMath.gripDrainPerTick(100, 50, 1.0);
		double drain100 = RodeoMath.gripDrainPerTick(100, 100, 1.0);
		assertTrue(drain5 > drain50);
		assertTrue(drain50 > drain100);

		assertTrue(RodeoMath.gripDrainPerTick(100, 50, 2.0) > RodeoMath.gripDrainPerTick(100, 50, 0.5));
	}

	@Test
	void penaltiesAndRecoveryScaleMonotonicallyWithDomestication() {
		assertTrue(RodeoMath.wrongKeyPenalty(5, 1.0) > RodeoMath.wrongKeyPenalty(100, 1.0));
		assertTrue(RodeoMath.timeoutPenalty(5, 1.0) > RodeoMath.timeoutPenalty(100, 1.0));
		assertTrue(RodeoMath.hitRecovery(5) < RodeoMath.hitRecovery(100));
	}

	@Test
	void nextPromptNeverRepeatsPrevious() {
		for (RodeoPrompt previous : RodeoPrompt.values()) {
			for (int pick = 0; pick < RodeoPrompt.count() - 1; pick++) {
				int fixedPick = pick;
				RodeoPrompt next = RodeoMath.nextPrompt(previous, bound -> fixedPick);
				assertNotEquals(previous, next);
			}
		}
	}

	@Test
	void formatDurationFormatsMinutesSecondsMillis() {
		assertEquals("00:00.000", RodeoMath.formatDuration(-50));
		assertEquals("00:00.000", RodeoMath.formatDuration(0));
		assertEquals("00:08.450", RodeoMath.formatDuration(8450));
		assertEquals("02:05.005", RodeoMath.formatDuration(125_005));
		assertEquals("09:09.099", RodeoMath.formatDuration(549_099));
		assertEquals("10:10.100", RodeoMath.formatDuration(610_100));
		assertEquals("99:59.999", RodeoMath.formatDuration(5_999_999));
		assertEquals("100:00.000", RodeoMath.formatDuration(6_000_000));
		assertEquals("35791:23.647", RodeoMath.formatDuration(Integer.MAX_VALUE));
	}

	@Test
	void promptIndexFollowsDeclarationOrder() {
		RodeoPrompt[] prompts = RodeoPrompt.values();
		assertEquals(prompts.length, RodeoPrompt.count());
		for (int i = 0; i < prompts.length; i++) {
			assertEquals(prompts[i], RodeoPrompt.atIndex(i));
		}
	}

	@Test
	void promptFromIdValidatesBounds() {
		assertNull(RodeoPrompt.fromId(-1));
		assertNull(RodeoPrompt.fromId(RodeoPrompt.count()));
		for (RodeoPrompt prompt : RodeoPrompt.values()) {
			assertEquals(prompt, RodeoPrompt.fromId(prompt.id()));
		}
	}
}
