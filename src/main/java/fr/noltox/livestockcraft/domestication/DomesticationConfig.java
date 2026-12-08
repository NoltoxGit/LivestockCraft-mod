package fr.noltox.livestockcraft.domestication;

/**
 * Tunable rate inheritance.
 *
 * @param stepsGainedPerBirth steps a child gains over its parents' average rate
 */
public record DomesticationConfig(int stepsGainedPerBirth) {

	public static final int MAX_STEPS_GAINED_PER_BIRTH = 20;

	public static final DomesticationConfig DEFAULT = new DomesticationConfig(1);

	public DomesticationConfig {
		if (stepsGainedPerBirth < 0 || stepsGainedPerBirth > MAX_STEPS_GAINED_PER_BIRTH) {
			throw new IllegalArgumentException(
				"stepsGainedPerBirth must be between 0 and " + MAX_STEPS_GAINED_PER_BIRTH + ", got " + stepsGainedPerBirth);
		}
	}
}
