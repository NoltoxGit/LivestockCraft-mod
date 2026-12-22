package fr.noltox.livestockcraft.domestication.chicken;

import java.util.function.IntUnaryOperator;

/** Time between two eggs of a hen, drawn between two bounds in minutes for each egg. */
public record LayTime(int minMinutes, int maxMinutes) {

	/** One day. */
	public static final int MAX_MINUTES = 1440;
	private static final int TICKS_PER_MINUTE = 1200;

	public LayTime {
		if (minMinutes < 1 || maxMinutes < minMinutes || maxMinutes > MAX_MINUTES) {
			throw new IllegalArgumentException("Lay time out of range: " + minMinutes + "-" + maxMinutes);
		}
	}

	/** Reads {@code "10-15"}, the form of {@link #toString}. */
	public static LayTime parse(String text) {
		String[] bounds = text.split("-", -1);
		if (bounds.length != 2) {
			throw new IllegalArgumentException("Expected min-max: " + text);
		}
		return new LayTime(Integer.parseInt(bounds[0].strip()), Integer.parseInt(bounds[1].strip()));
	}

	/** Ticks until the next egg. {@code randomInt} gives a random number from 0 to its argument, excluded. */
	public int nextTicks(IntUnaryOperator randomInt) {
		return minMinutes * TICKS_PER_MINUTE + randomInt.applyAsInt((maxMinutes - minMinutes) * TICKS_PER_MINUTE + 1);
	}

	@Override
	public String toString() {
		return minMinutes + "-" + maxMinutes;
	}
}
