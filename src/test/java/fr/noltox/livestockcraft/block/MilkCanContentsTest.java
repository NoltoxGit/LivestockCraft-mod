package fr.noltox.livestockcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MilkCanContentsTest {

	@Test
	void pourFillsAnEmptyOrSameTypeCanUpToCapacity() {
		assertTrue(MilkCanContents.canPour(MilkType.EMPTY, 0, MilkType.COLD));
		assertTrue(MilkCanContents.canPour(MilkType.COLD, 7, MilkType.COLD));
		assertFalse(MilkCanContents.canPour(MilkType.COLD, MilkCanContents.CAPACITY, MilkType.COLD));
		assertFalse(MilkCanContents.canPour(MilkType.EMPTY, 0, MilkType.EMPTY));
	}

	@Test
	void pourRefusesAnotherMilkType() {
		assertFalse(MilkCanContents.canPour(MilkType.VANILLA, 3, MilkType.COLD));
		assertFalse(MilkCanContents.canPour(MilkType.WARM, 1, MilkType.VANILLA));
	}

	@Test
	void drawingTheLastBucketEmptiesTheCan() {
		assertEquals(MilkType.EMPTY, MilkCanContents.afterDraw(MilkType.WARM, 1));
		assertEquals(MilkType.WARM, MilkCanContents.afterDraw(MilkType.WARM, 2));
	}

	@Test
	void comparatorFollowsTheLevel() {
		assertEquals(0, MilkCanContents.comparatorSignal(0));
		assertEquals(2, MilkCanContents.comparatorSignal(1));
		assertEquals(15, MilkCanContents.comparatorSignal(MilkCanContents.CAPACITY));
	}
}
