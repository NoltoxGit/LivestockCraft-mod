package fr.noltox.livestockcraft.config;

import fr.noltox.livestockcraft.domestication.DomesticationConfig;
import fr.noltox.livestockcraft.rodeo.RodeoConfig;

/**
 * All values read from {@code livestockcraft.toml}.
 *
 * @param domestication               rate inheritance
 * @param rodeo                       rodeo mini-game settings
 * @param milkCooldownSeconds         seconds before the same bovine can be milked again
 * @param bovineSpawnWeightMultiplier multiplier on the bovine spawn weight, which equals the vanilla cow weight at 1.0
 * @param reduceVanillaCowWeight      halve the vanilla cow weight in bovine biomes
 * @param chickens                    chicken spawns and egg laying
 */
public record LivestockCraftConfig(DomesticationConfig domestication, RodeoConfig rodeo, int milkCooldownSeconds,
	double bovineSpawnWeightMultiplier, boolean reduceVanillaCowWeight, ChickenConfig chickens, PigConfig pigs) {
	public LivestockCraftConfig(DomesticationConfig domestication, RodeoConfig rodeo, int milkCooldownSeconds,
		double bovineSpawnWeightMultiplier, boolean reduceVanillaCowWeight, ChickenConfig chickens) {
		this(domestication, rodeo, milkCooldownSeconds, bovineSpawnWeightMultiplier, reduceVanillaCowWeight, chickens,
			PigConfig.DEFAULT);
	}

	public static final int MAX_MILK_COOLDOWN_SECONDS = 86_400;
	public static final double MAX_SPAWN_WEIGHT_MULTIPLIER = 10.0;

	public static final LivestockCraftConfig DEFAULT = new LivestockCraftConfig(
		DomesticationConfig.DEFAULT, RodeoConfig.DEFAULT, 60, 1.0, false, ChickenConfig.DEFAULT);

	public LivestockCraftConfig {
		if (milkCooldownSeconds < 0 || milkCooldownSeconds > MAX_MILK_COOLDOWN_SECONDS) {
			throw new IllegalArgumentException("milkCooldownSeconds out of range: " + milkCooldownSeconds);
		}
		if (!(bovineSpawnWeightMultiplier >= 0 && bovineSpawnWeightMultiplier <= MAX_SPAWN_WEIGHT_MULTIPLIER)) {
			throw new IllegalArgumentException("bovineSpawnWeightMultiplier out of range: " + bovineSpawnWeightMultiplier);
		}
	}

	/** Bovine spawn weight in a biome where the vanilla cow spawns with {@code cowWeight}; 0 means no bovine. */
	public int bovineSpawnWeight(int cowWeight) {
		return (int) Math.round(cowWeight * bovineSpawnWeightMultiplier);
	}

	/** Vanilla cow spawn weight once bovines spawn next to it; never below 1, so cows never disappear. */
	public int cowSpawnWeight(int cowWeight) {
		return reduceVanillaCowWeight ? Math.max(1, cowWeight / 2) : cowWeight;
	}
}
