package fr.noltox.livestockcraft.config;

import fr.noltox.livestockcraft.domestication.chicken.LayTime;

/**
 * The {@code [chickens]} settings.
 *
 * @param spawnWeightMultiplier      multiplier on the spawn weight, which equals the vanilla chicken weight at 1.0
 * @param reduceVanillaChickenWeight halve the vanilla chicken weight where ours spawn
 * @param stage0LayTime              time between two eggs of a hen below 50%, then at each later stage; same for every climate
 */
public record ChickenConfig(
	double spawnWeightMultiplier,
	boolean reduceVanillaChickenWeight,
	LayTime stage0LayTime,
	LayTime stage50LayTime,
	LayTime stage75LayTime,
	LayTime stage100LayTime
) {

	/** A vanilla chicken lays every 5 to 10 minutes. */
	public static final ChickenConfig DEFAULT = new ChickenConfig(1.0, false,
		new LayTime(10, 15), new LayTime(7, 12), new LayTime(5, 10), new LayTime(3, 5));

	public ChickenConfig {
		if (!(spawnWeightMultiplier >= 0 && spawnWeightMultiplier <= LivestockCraftConfig.MAX_SPAWN_WEIGHT_MULTIPLIER)) {
			throw new IllegalArgumentException("spawnWeightMultiplier out of range: " + spawnWeightMultiplier);
		}
	}

	/** Lay time of a hen at a stage of {@code ChickenDomestication}. */
	public LayTime layTime(int stage) {
		return switch (stage) {
			case 2 -> stage50LayTime;
			case 3 -> stage75LayTime;
			case 4 -> stage100LayTime;
			default -> stage0LayTime;
		};
	}

	/** Our spawn weight in a biome where the vanilla chicken spawns with {@code vanillaWeight}; 0 means none. */
	public int spawnWeight(int vanillaWeight) {
		return (int) Math.round(vanillaWeight * spawnWeightMultiplier);
	}

	/** Vanilla chicken spawn weight once ours spawn next to it; never below 1, so vanilla chickens never disappear. */
	public int vanillaSpawnWeight(int vanillaWeight) {
		return reduceVanillaChickenWeight ? Math.max(1, vanillaWeight / 2) : vanillaWeight;
	}
}
