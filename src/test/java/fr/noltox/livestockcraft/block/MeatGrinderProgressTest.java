package fr.noltox.livestockcraft.block;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MeatGrinderProgressTest {

	@Test
	void canAcceptInputRequiresBothSlotsEmpty() {
		assertTrue(MeatGrinderProgress.canAcceptInput(true, true));
		assertFalse(MeatGrinderProgress.canAcceptInput(false, true));
		assertFalse(MeatGrinderProgress.canAcceptInput(true, false));
		assertFalse(MeatGrinderProgress.canAcceptInput(false, false));
	}
}
