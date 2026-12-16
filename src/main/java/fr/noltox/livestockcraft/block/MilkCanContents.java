package fr.noltox.livestockcraft.block;

/** Pure rules of a Milk Can: how many buckets it holds and which milk it accepts. */
public final class MilkCanContents {

	/** Buckets a can holds. */
	public static final int CAPACITY = 8;

	private MilkCanContents() {
	}

	/** A can takes a bucket of milk when it is empty, or holds the same milk and has room left. */
	public static boolean canPour(MilkType current, int level, MilkType poured) {
		return poured != MilkType.EMPTY && level < CAPACITY && (current == MilkType.EMPTY || current == poured);
	}

	/** Content left after drawing one bucket from a can holding {@code level} buckets. */
	public static MilkType afterDraw(MilkType current, int level) {
		return level <= 1 ? MilkType.EMPTY : current;
	}

	/** Comparator signal: 0 when empty, 15 when full, at least 1 for any milk. */
	public static int comparatorSignal(int level) {
		return (level * 15 + CAPACITY - 1) / CAPACITY;
	}
}
