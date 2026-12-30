package fr.noltox.livestockcraft.config;

import fr.noltox.livestockcraft.domestication.chicken.LayTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PigConfigTest {

	@Test
	void customPigSettingsSurviveReload() {
		String text = ConfigFile.render(LivestockCraftConfig.DEFAULT)
			.replace("digMinutes0 = [5, 10]", "digMinutes0 = [6, 9]")
			.replace("reduceVanillaPigWeight = false", "reduceVanillaPigWeight = true");
		assertEquals(new PigConfig(1.0, true, new LayTime(6, 9), new LayTime(1, 2)), ConfigFile.read(text).config().pigs());
	}

	@Test
	void delayFallsAtEveryBreedingStep() {
		for (int rate = 25; rate <= 100; rate += 5) {
			assertEquals(6000 - 48 * rate, PigConfig.DEFAULT.nextDelay(rate, bound -> 0));
			assertEquals(12000 - 96 * rate, PigConfig.DEFAULT.nextDelay(rate, bound -> bound - 1));
		}
	}
}
