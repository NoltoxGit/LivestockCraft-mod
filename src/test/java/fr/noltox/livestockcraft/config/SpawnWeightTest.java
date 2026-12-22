package fr.noltox.livestockcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import fr.noltox.livestockcraft.domestication.DomesticationConfig;
import fr.noltox.livestockcraft.domestication.chicken.LayTime;
import fr.noltox.livestockcraft.rodeo.RodeoConfig;

import org.junit.jupiter.api.Test;

class SpawnWeightTest {

	private static LivestockCraftConfig config(double multiplier, boolean reduceCows) {
		return new LivestockCraftConfig(DomesticationConfig.DEFAULT, RodeoConfig.DEFAULT, 60, multiplier, reduceCows,
			ChickenConfig.DEFAULT);
	}

	@Test
	void defaultsMatchTheVanillaCow() {
		assertEquals(8, LivestockCraftConfig.DEFAULT.bovineSpawnWeight(8));
		assertEquals(8, LivestockCraftConfig.DEFAULT.cowSpawnWeight(8));
	}

	@Test
	void multiplierScalesAndRoundsTheBovineWeight() {
		assertEquals(12, config(1.5, false).bovineSpawnWeight(8));
		assertEquals(1, config(0.1, false).bovineSpawnWeight(8));
		assertEquals(0, config(0, false).bovineSpawnWeight(8));
	}

	@Test
	void reducedCowWeightIsHalvedButNeverZero() {
		assertEquals(4, config(1, true).cowSpawnWeight(8));
		assertEquals(1, config(1, true).cowSpawnWeight(1));
	}

	@Test
	void chickenWeightsFollowTheSameRules() {
		assertEquals(10, ChickenConfig.DEFAULT.spawnWeight(10));
		assertEquals(10, ChickenConfig.DEFAULT.vanillaSpawnWeight(10));
		ChickenConfig config = new ChickenConfig(0.5, true, new LayTime(1, 1), new LayTime(1, 1), new LayTime(1, 1), new LayTime(1, 1));
		assertEquals(5, config.spawnWeight(10));
		assertEquals(5, config.vanillaSpawnWeight(10));
		assertEquals(1, config.vanillaSpawnWeight(1));
	}
}
