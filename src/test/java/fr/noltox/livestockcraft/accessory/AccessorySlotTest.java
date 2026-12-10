package fr.noltox.livestockcraft.accessory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

class AccessorySlotTest {

	@Test
	void hasThreeUniqueSequentialSlots() {
		assertEquals(3, AccessorySlot.COUNT);
		assertEquals(AccessorySlot.COUNT, AccessorySlot.VALUES.size());

		Set<String> ids = new HashSet<>();
		for (int i = 0; i < AccessorySlot.COUNT; i++) {
			AccessorySlot slot = AccessorySlot.VALUES.get(i);
			assertEquals(i, slot.index());
			assertEquals(slot, AccessorySlot.byIndex(i).orElseThrow());
			assertEquals(slot, AccessorySlot.byId(slot.id()).orElseThrow());
			assertTrue(ids.add(slot.id()));
		}
	}

	@Test
	void rejectsOutOfRangeIndexAndUnknownId() {
		assertTrue(AccessorySlot.byIndex(-1).isEmpty());
		assertTrue(AccessorySlot.byIndex(AccessorySlot.COUNT).isEmpty());
		assertTrue(AccessorySlot.byId("").isEmpty());
		assertTrue(AccessorySlot.byId("tail").isEmpty());
	}

	@Test
	void exposesExpectedTagsAndTranslationKeys() {
		assertEquals("bovine_head_accessories", AccessorySlot.HEAD.tagPath());
		assertEquals("bovine_body_accessories", AccessorySlot.BODY.tagPath());
		assertEquals("bovine_legs_accessories", AccessorySlot.LEGS.tagPath());

		assertEquals("livestockcraft.accessory.slot.head", AccessorySlot.HEAD.translationKey());
		assertEquals("livestockcraft.accessory.slot.body", AccessorySlot.BODY.translationKey());
		assertEquals("livestockcraft.accessory.slot.legs", AccessorySlot.LEGS.translationKey());
	}
}
