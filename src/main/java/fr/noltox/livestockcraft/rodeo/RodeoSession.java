package fr.noltox.livestockcraft.rodeo;

import org.jetbrains.annotations.Nullable;

import java.util.function.IntUnaryOperator;

/**
 * Pure server-side state machine for one rodeo ride, free of Minecraft dependencies for direct unit testing.
 */
public final class RodeoSession {

	/** Ticks after a hit during which an accidental repeat of the cleared prompt is ignored. */
	private static final int INPUT_GRACE_TICKS = 2;

	private final int domesticationRate;
	private final double difficultyMultiplier;
	private int elapsedTicks;
	private double grip = 1.0;
	private int combo;
	private RodeoPrompt currentPrompt;
	private @Nullable RodeoPrompt previousPrompt;
	private int promptWindowTicks;
	private int promptRemainingTicks;
	private int inputGraceTicks;
	private boolean finished;

	/** Result of a tick or player input on the session. */
	public enum Outcome {
		NONE,
		HIT,
		MISS,
		TIMEOUT,
		BUCKED
	}

	public RodeoSession(int domesticationRate, double difficultyMultiplier, IntUnaryOperator randomInt) {
		this.domesticationRate = domesticationRate;
		this.difficultyMultiplier = difficultyMultiplier;
		RodeoPrompt[] values = RodeoPrompt.values();
		this.currentPrompt = values[randomInt.applyAsInt(values.length)];
		this.promptWindowTicks = RodeoMath.promptWindowTicks(0, domesticationRate, difficultyMultiplier);
		this.promptRemainingTicks = this.promptWindowTicks;
	}

	/** Advances the rodeo by one server tick (50 ms). */
	public Outcome tick(IntUnaryOperator randomInt) {
		if (finished) {
			return Outcome.BUCKED;
		}
		elapsedTicks++;
		if (inputGraceTicks > 0) {
			inputGraceTicks--;
		}
		grip -= RodeoMath.gripDrainPerTick(elapsedTicks, domesticationRate, difficultyMultiplier);
		promptRemainingTicks--;
		if (promptRemainingTicks <= 0) {
			grip -= RodeoMath.timeoutPenalty(domesticationRate, difficultyMultiplier);
			combo = 0;
			rollNextPrompt(randomInt);
			if (grip <= 0.0) {
				grip = 0.0;
				finished = true;
				return Outcome.BUCKED;
			}
			return Outcome.TIMEOUT;
		}
		if (grip <= 0.0) {
			grip = 0.0;
			finished = true;
			return Outcome.BUCKED;
		}
		return Outcome.NONE;
	}

	/** Processes one movement key press from the rider. */
	public Outcome handleInput(RodeoPrompt pressed, IntUnaryOperator randomInt) {
		if (finished) {
			return Outcome.BUCKED;
		}
		if (pressed == currentPrompt) {
			grip = Math.min(1.0, grip + RodeoMath.hitRecovery(domesticationRate));
			combo++;
			previousPrompt = currentPrompt;
			rollNextPrompt(randomInt);
			inputGraceTicks = INPUT_GRACE_TICKS;
			return Outcome.HIT;
		}
		if (inputGraceTicks > 0 && pressed == previousPrompt) {
			return Outcome.NONE;
		}
		grip -= RodeoMath.wrongKeyPenalty(domesticationRate, difficultyMultiplier);
		combo = 0;
		if (grip <= 0.0) {
			grip = 0.0;
			finished = true;
			return Outcome.BUCKED;
		}
		return Outcome.MISS;
	}

	private void rollNextPrompt(IntUnaryOperator randomInt) {
		currentPrompt = RodeoMath.nextPrompt(currentPrompt, randomInt);
		promptWindowTicks = RodeoMath.promptWindowTicks(elapsedTicks, domesticationRate, difficultyMultiplier);
		promptRemainingTicks = promptWindowTicks;
	}

	public int elapsedTicks() {
		return elapsedTicks;
	}

	public int elapsedMs() {
		return elapsedTicks * RodeoMath.MS_PER_TICK;
	}

	public double grip() {
		return grip;
	}

	public double gripDrainPerSec() {
		return RodeoMath.gripDrainPerTick(elapsedTicks, domesticationRate, difficultyMultiplier)
			* RodeoMath.TICKS_PER_SECOND;
	}

	public RodeoPrompt currentPrompt() {
		return currentPrompt;
	}

	public int promptWindowMs() {
		return promptWindowTicks * RodeoMath.MS_PER_TICK;
	}

	public int promptRemainingMs() {
		return Math.max(0, promptRemainingTicks) * RodeoMath.MS_PER_TICK;
	}

	public int combo() {
		return combo;
	}

	public boolean isFinished() {
		return finished;
	}
}
