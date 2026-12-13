package fr.noltox.livestockcraft.rodeo;

import fr.noltox.livestockcraft.domestication.DomesticationMath;

import java.util.function.IntUnaryOperator;

/**
 * Pure math for the rodeo mini-game: difficulty scaling by domestication rate, exponential QTE acceleration,
 * grip drain/recovery, prompt selection, and timer formatting.
 */
public final class RodeoMath {

	public static final int MS_PER_TICK = 50;
	public static final int TICKS_PER_SECOND = 20;
	public static final int MIN_PROMPT_TICKS = 7;

	/** Taming sets the rate to one step, so this is the lowest rate a rideable bovine can have. */
	private static final int MIN_TAMED_RATE = DomesticationMath.STEP;
	private static final int MAX_RATE = DomesticationMath.MAX_RATE;
	private static final double MAX_GRIP_DRAIN_PER_TICK = 0.06;

	private RodeoMath() {
	}

	/**
	 * How wild a domesticated bovine still is, from {@code 1.0} at the tamed rate (hardest)
	 * down to {@code 0.0} at the maximum rate (easiest).
	 */
	public static double wildness(int domesticationRate) {
		int clamped = Math.clamp(domesticationRate, MIN_TAMED_RATE, MAX_RATE);
		return (MAX_RATE - clamped) / (double) (MAX_RATE - MIN_TAMED_RATE);
	}

	/**
	 * Reaction window (in ticks) for a QTE prompt at {@code elapsedTicks}. Shrinks exponentially over time
	 * down to {@value #MIN_PROMPT_TICKS} ticks (0.35 s).
	 */
	public static int promptWindowTicks(int elapsedTicks, int domesticationRate, double difficultyMultiplier) {
		double t = Math.max(0, elapsedTicks) / (double) TICKS_PER_SECOND;
		double w = wildness(domesticationRate);
		double diff = Math.max(RodeoConfig.MIN_DIFFICULTY, difficultyMultiplier);
		double baseSec = lerp(2.20, 1.45, w) / diff;
		double decayPerSec = lerp(0.045, 0.085, w) * diff;
		double sec = Math.max(0.35, baseSec * Math.exp(-decayPerSec * t));
		return Math.max(MIN_PROMPT_TICKS, (int) Math.round(sec * TICKS_PER_SECOND));
	}

	/**
	 * Passive grip lost per tick at {@code elapsedTicks}, growing exponentially as the ride goes on.
	 */
	public static double gripDrainPerTick(int elapsedTicks, int domesticationRate, double difficultyMultiplier) {
		double t = Math.max(0, elapsedTicks) / (double) TICKS_PER_SECOND;
		double w = wildness(domesticationRate);
		double diff = Math.max(RodeoConfig.MIN_DIFFICULTY, difficultyMultiplier);
		double drainPerSec = lerp(0.05, 0.09, w) * diff * Math.exp(0.05 * t * Math.sqrt(diff));
		return Math.min(MAX_GRIP_DRAIN_PER_TICK, drainPerSec / TICKS_PER_SECOND);
	}

	/** Grip lost when pressing a wrong movement key. */
	public static double wrongKeyPenalty(int domesticationRate, double difficultyMultiplier) {
		double w = wildness(domesticationRate);
		double diff = Math.max(RodeoConfig.MIN_DIFFICULTY, difficultyMultiplier);
		return Math.clamp(lerp(0.22, 0.32, w) * Math.sqrt(diff), 0.10, 0.60);
	}

	/** Grip lost when a QTE prompt expires before being answered. */
	public static double timeoutPenalty(int domesticationRate, double difficultyMultiplier) {
		double w = wildness(domesticationRate);
		double diff = Math.max(RodeoConfig.MIN_DIFFICULTY, difficultyMultiplier);
		return Math.clamp(lerp(0.28, 0.40, w) * Math.sqrt(diff), 0.12, 0.70);
	}

	/** Grip recovered when hitting the requested movement key in time. */
	public static double hitRecovery(int domesticationRate) {
		return lerp(0.20, 0.16, wildness(domesticationRate));
	}

	/**
	 * Picks the next QTE prompt, never repeating {@code previous} so consecutive prompts are unambiguous.
	 */
	public static RodeoPrompt nextPrompt(RodeoPrompt previous, IntUnaryOperator randomInt) {
		int last = RodeoPrompt.count() - 1;
		RodeoPrompt candidate = RodeoPrompt.atIndex(randomInt.applyAsInt(last));
		return candidate == previous ? RodeoPrompt.atIndex(last) : candidate;
	}

	/** Formats a non-negative duration in milliseconds as {@code MM:SS.SSS}. */
	public static String formatDuration(int totalMillis) {
		int clamped = Math.max(0, totalMillis);
		int minutes = clamped / 60_000;
		int seconds = (clamped % 60_000) / 1_000;
		int millis = clamped % 1_000;
		// The HUD formats the timer every frame. Pad directly to avoid creating a Formatter.
		return (minutes < 10 ? "0" : "") + minutes
			+ (seconds < 10 ? ":0" : ":") + seconds
			+ (millis < 10 ? ".00" : millis < 100 ? ".0" : ".") + millis;
	}

	private static double lerp(double a, double b, double t) {
		return a + (b - a) * t;
	}
}
