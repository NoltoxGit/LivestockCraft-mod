package fr.noltox.livestockcraft.accessory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AccessorySlotTest {

	@Test
	void hasThreeSequentialSlots() {
		assertEquals(3, AccessorySlot.COUNT);
		for (int i = 0; i < AccessorySlot.COUNT; i++) {
			AccessorySlot slot = AccessorySlot.VALUES.get(i);
			assertEquals(i, slot.index());
			assertEquals(slot, AccessorySlot.byIndex(i).orElseThrow());
		}
	}

	@Test
	void rejectsOutOfRangeIndex() {
		assertTrue(AccessorySlot.byIndex(-1).isEmpty());
		assertTrue(AccessorySlot.byIndex(AccessorySlot.COUNT).isEmpty());
	}

	@Test
	void exposesTranslationKeys() {
		assertEquals("livestockcraft.accessory.slot.head", AccessorySlot.HEAD.translationKey());
		assertEquals("livestockcraft.accessory.slot.body", AccessorySlot.BODY.translationKey());
		assertEquals("livestockcraft.accessory.slot.legs", AccessorySlot.LEGS.translationKey());
	}
}
