package fr.noltox.livestockcraft.rodeo;

/**
 * Tunable settings for the bovine rodeo mini-game.
 *
 * @param enabled              whether domesticated adult bovines can be ridden with a bull rope
 * @param difficultyMultiplier multiplier on QTE speed and grip drain ({@code [MIN_DIFFICULTY, MAX_DIFFICULTY]})
 */
public record RodeoConfig(boolean enabled, double difficultyMultiplier) {

	public static final double MIN_DIFFICULTY = 0.25;
	public static final double MAX_DIFFICULTY = 4.0;

	public static final RodeoConfig DEFAULT = new RodeoConfig(true, 1.0);

	public RodeoConfig {
		if (!(difficultyMultiplier >= MIN_DIFFICULTY && difficultyMultiplier <= MAX_DIFFICULTY)) {
			throw new IllegalArgumentException(
				"difficultyMultiplier must be between " + MIN_DIFFICULTY + " and " + MAX_DIFFICULTY + ", got " + difficultyMultiplier);
		}
	}
}
