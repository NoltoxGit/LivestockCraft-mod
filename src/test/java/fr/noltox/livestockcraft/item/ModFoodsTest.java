package fr.noltox.livestockcraft.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ModFoodsTest {

	private static final float VANILLA_EAT_SECONDS = 1.6F;
	private static final int VANILLA_COOKED_BEEF_NUTRITION = 8;
	private static final float VANILLA_COOKED_BEEF_SATURATION_MODIFIER = 0.8F;

	@Test
	void toughBeefIsWeakerAndSlowerThanPatty() {
		assertTrue(ModFoods.FoodSpec.TOUGH_BEEF.eatSeconds() > VANILLA_EAT_SECONDS);
		assertTrue(ModFoods.FoodSpec.TOUGH_BEEF.nutrition() < ModFoods.FoodSpec.BEEF_PATTY.nutrition());
		assertTrue(ModFoods.FoodSpec.COOKED_TOUGH_BEEF.eatSeconds() > VANILLA_EAT_SECONDS);
		assertTrue(ModFoods.FoodSpec.COOKED_TOUGH_BEEF.nutrition() < ModFoods.FoodSpec.COOKED_BEEF_PATTY.nutrition());
	}

	@Test
	void pattyUsesVanillaEatingSpeedAndRewardsGrinding() {
		assertEquals(VANILLA_EAT_SECONDS, ModFoods.FoodSpec.BEEF_PATTY.eatSeconds());
		assertEquals(VANILLA_EAT_SECONDS, ModFoods.FoodSpec.COOKED_BEEF_PATTY.eatSeconds());
		assertTrue(ModFoods.FoodSpec.COOKED_BEEF_PATTY.nutrition() > ModFoods.FoodSpec.COOKED_TOUGH_BEEF.nutrition());
		assertTrue(ModFoods.FoodSpec.COOKED_BEEF_PATTY.saturationModifier() > ModFoods.FoodSpec.COOKED_TOUGH_BEEF.saturationModifier());
	}

	@Test
	void cookedPrimeBeefMatchesSteakStatsWithFasterEatingAndRegeneration() {
		assertEquals(VANILLA_COOKED_BEEF_NUTRITION, ModFoods.FoodSpec.COOKED_PRIME_BEEF.nutrition());
		assertEquals(VANILLA_COOKED_BEEF_SATURATION_MODIFIER, ModFoods.FoodSpec.COOKED_PRIME_BEEF.saturationModifier());
		assertTrue(ModFoods.FoodSpec.COOKED_PRIME_BEEF.eatSeconds() < VANILLA_EAT_SECONDS);
		assertEquals(80, ModFoods.FoodSpec.COOKED_PRIME_BEEF.regenerationTicks());
	}
}
