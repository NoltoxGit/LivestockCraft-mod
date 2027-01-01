package fr.noltox.livestockcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PigTroughContentsTest {

	@Test
	void threeSectionsChangeTogetherAtThreeSixAndNineAndRejectOverflow() {
		PigTroughContents contents = new PigTroughContents(3, 0);
		int[] expected = {0, 0, 0, 1, 1, 1, 2, 2, 2, 3};
		for (int buckets = 0; buckets < expected.length; buckets++) {
			assertEquals(buckets, contents.buckets());
			assertEquals(expected[buckets], contents.level());
			contents = contents.pour();
		}
		assertEquals(9, contents.buckets());
	}

	@Test
	void drinkingTakesOneBucketAndStopsWhenEmpty() {
		PigTroughContents contents = new PigTroughContents(3, 3).drink();
		assertEquals(2, contents.buckets());
		assertEquals(0, contents.level());
		assertEquals(0, new PigTroughContents(3, 0).drink().buckets());
	}

	@Test
	void sharesPreserveEveryBucketForAllFillLevels() {
		for (int size = 1; size <= 16; size++) {
			for (int buckets = 0; buckets <= size * 3; buckets++) {
				PigTroughContents contents = new PigTroughContents(size, buckets);
				int stored = 0;
				for (int i = 0; i < size; i++) {
					stored += storedInSection(contents, i);
				}
				assertEquals(buckets, stored);
			}
		}
	}

	private static int storedInSection(PigTroughContents contents, int index) {
		return contents.level() + (contents.hasExtra(index) ? 1 : 0);
	}
}
