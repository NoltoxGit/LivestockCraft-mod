package fr.noltox.livestockcraft.config;
import fr.noltox.livestockcraft.domestication.chicken.LayTime;
import java.util.function.IntUnaryOperator;

public record PigConfig(double spawnWeightMultiplier, boolean reduceVanillaPigWeight, LayTime start, LayTime end) {
	public static final PigConfig DEFAULT = new PigConfig(1.0, false, new LayTime(10, 20), new LayTime(2, 4));
	public PigConfig {
		if (!(spawnWeightMultiplier >= 0 && spawnWeightMultiplier <= LivestockCraftConfig.MAX_SPAWN_WEIGHT_MULTIPLIER)
			|| start.minMinutes() < end.minMinutes() || start.maxMinutes() < end.maxMinutes()) {
			throw new IllegalArgumentException("Invalid pig spawn weight or digging intervals");
		}
	}

	public int spawnWeight(int weight) {
		return (int) Math.round(weight * spawnWeightMultiplier);
	}

	public int nextDelay(int rate, IntUnaryOperator draw) {
		int min = 12 * ((100 - rate) * start.minMinutes() + rate * end.minMinutes());
		int max = 12 * ((100 - rate) * start.maxMinutes() + rate * end.maxMinutes());
		return min + draw.applyAsInt(max - min + 1);
	}
}
