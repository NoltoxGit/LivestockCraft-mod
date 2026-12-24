package fr.noltox.livestockcraft.domestication.chicken;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.noltox.livestockcraft.domestication.Climate;
import fr.noltox.livestockcraft.domestication.DomesticationMath;

import java.util.List;

import org.junit.jupiter.api.Test;

class ChickenDomesticationTest {

	private static String skinAt(int rate) {
		return skinAt(Climate.TEMPERATE, rate);
	}

	private static String skinAt(Climate climate, int rate) {
		return ChickenDomestication.skinIds(climate).get(DomesticationMath.stageOf(rate, ChickenDomestication.STAGE_THRESHOLDS));
	}

	@Test
	void everyStageHasASkin() {
		for (Climate climate : Climate.values()) {
			assertEquals(ChickenDomestication.STAGE_THRESHOLDS.size(), ChickenDomestication.skinIds(climate).size());
		}
	}

	@Test
	void coldChickensHaveTheirOwnBreeds() {
		assertEquals("red_junglefowl_feathered_wild", skinAt(Climate.COLD, 5));
		assertEquals("red_junglefowl_feathered", skinAt(Climate.COLD, 25));
		assertEquals("houdan", skinAt(Climate.COLD, 50));
		assertEquals("cochin", skinAt(Climate.COLD, 75));
		assertEquals("faverolles", skinAt(Climate.COLD, 100));
		assertEquals("livestockcraft.breed.red_junglefowl_feathered", ChickenDomestication.breedKey(skinAt(Climate.COLD, 0)));
		assertEquals("red_junglefowl_feathered_baby", ChickenDomestication.chickSkinId(skinAt(Climate.COLD, 0)));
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
	void warmChickensHaveTheirOwnBreeds() {
		assertEquals("red_junglefowl_naked_neck_wild", skinAt(Climate.WARM, 5));
		assertEquals("red_junglefowl_naked_neck", skinAt(Climate.WARM, 25));
		assertEquals("naked_neck", skinAt(Climate.WARM, 50));
		assertEquals("malay_game", skinAt(Climate.WARM, 75));
		assertEquals("leghorn", skinAt(Climate.WARM, 100));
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
