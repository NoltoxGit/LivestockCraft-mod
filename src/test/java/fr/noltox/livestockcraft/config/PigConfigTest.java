package fr.noltox.livestockcraft.config;

import fr.noltox.livestockcraft.domestication.chicken.LayTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PigConfigTest {

	@Test
	void customPigSettingsSurviveReload() {
		String text = ConfigFile.render(LivestockCraftConfig.DEFAULT)
			.replace("digMinutes0 = [10, 20]", "digMinutes0 = [12, 18]")
			.replace("reduceVanillaPigWeight = false", "reduceVanillaPigWeight = true");
		assertEquals(new PigConfig(1.0, true, new LayTime(12, 18), new LayTime(2, 4)), ConfigFile.read(text).config().pigs());
	}

	@Test
	void delayFallsAtEveryBreedingStep() {
		for (int rate = 25; rate <= 100; rate += 5) {
			assertEquals(12000 - 96 * rate, PigConfig.DEFAULT.nextDelay(rate, bound -> 0));
			assertEquals(24000 - 192 * rate, PigConfig.DEFAULT.nextDelay(rate, bound -> bound - 1));
		}
	}
}
