package fr.noltox.livestockcraft.block;

/** Each section stores the visible level plus at most one bucket towards the next level. */
record PigTroughContents(int sections, int buckets) {

	static final int CAPACITY = 3;

	int capacity() {
		return sections * CAPACITY;
	}

	int level() {
		return buckets / sections;
	}

	boolean hasExtra(int index) {
		return index < buckets % sections;
	}

	PigTroughContents pour() {
		return buckets < capacity() ? new PigTroughContents(sections, buckets + 1) : this;
	}

	PigTroughContents drink() {
		return buckets > 0 ? new PigTroughContents(sections, buckets - 1) : this;
	}
}
