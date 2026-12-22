package fr.noltox.livestockcraft.domestication.chicken;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.noltox.livestockcraft.domestication.DomesticationMath;

import java.util.List;

import org.junit.jupiter.api.Test;

class ChickenDomesticationTest {

	private static String skinAt(int rate) {
		return ChickenDomestication.SKIN_IDS.get(DomesticationMath.stageOf(rate, ChickenDomestication.STAGE_THRESHOLDS));
	}

	@Test
	void everyStageHasASkin() {
		assertEquals(ChickenDomestication.STAGE_THRESHOLDS.size(), ChickenDomestication.SKIN_IDS.size());
	}

	@Test
	void breedFollowsTheRate() {
		assertEquals("red_junglefowl_wild", skinAt(0));
		// Tamed at 5%, but with the wild look until 25%.
		assertEquals("red_junglefowl_wild", skinAt(5));
		assertEquals("red_junglefowl_wild", skinAt(20));
		assertEquals("red_junglefowl", skinAt(25));
		assertEquals("brahma", skinAt(50));
		assertEquals("dorking", skinAt(75));
		assertEquals("dorking", skinAt(95));
		assertEquals("sussex", skinAt(100));
	}

	@Test
	void wildAndTamedJunglefowlShareTheirChick() {
		assertEquals("red_junglefowl_baby", ChickenDomestication.chickSkinId("red_junglefowl_wild"));
		assertEquals("red_junglefowl_baby", ChickenDomestication.chickSkinId("red_junglefowl"));
		assertEquals("sussex_baby", ChickenDomestication.chickSkinId("sussex"));
		assertEquals("sussex_rooster", ChickenDomestication.roosterTexture("sussex"));
	}

	@Test
	void eggsComeBetweenBothBounds() {
		LayTime time = new LayTime(5, 10);
		assertEquals(6000, time.nextTicks(bound -> 0));
		assertEquals(12_000, time.nextTicks(bound -> bound - 1));
		assertEquals(1200, new LayTime(1, 1).nextTicks(bound -> bound - 1));
	}

	@Test
	void layTimeIsReadBackFromItsText() {
		assertEquals(new LayTime(3, 5), LayTime.parse(new LayTime(3, 5).toString()));
		assertEquals(new LayTime(3, 5), LayTime.parse(" 3 - 5 "));
		for (String text : List.of("", "5", "5-3", "0-5", "a-b", "1-1441")) {
			assertThrows(IllegalArgumentException.class, () -> LayTime.parse(text), text);
		}
	}
}
