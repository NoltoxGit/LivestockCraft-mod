package fr.noltox.livestockcraft.block;

/**
 * Pure, loader-agnostic inventory rules for the Meat Grinder.
 */
public final class MeatGrinderProgress {

	public static final int SLOT_INPUT = 0;
	public static final int SLOT_OUTPUT = 1;
	public static final int SLOT_COUNT = 2;
	public static final int MAX_SLOT_STACK_SIZE = 1;

	private MeatGrinderProgress() {
	}

	/**
	 * Returns {@code true} only when both input and output slots are empty (strict 1-by-1 processing, no queue).
	 */
	public static boolean canAcceptInput(boolean inputEmpty, boolean outputEmpty) {
		return inputEmpty && outputEmpty;
	}
}
