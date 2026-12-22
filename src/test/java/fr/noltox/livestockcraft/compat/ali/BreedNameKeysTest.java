package fr.noltox.livestockcraft.compat.ali;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class BreedNameKeysTest {

	@Test
	void tamedAurochsAreNotRepeatedAndTheTemperateOneUsesTheEntityName() {
		assertEquals(List.of("entity.livestockcraft.bovine", "livestockcraft.breed.aurochs_cold",
			"livestockcraft.breed.humped_aurochs", "livestockcraft.breed.holstein"),
			BreedNameKeys.of(List.of("aurochs", "aurochs_tame", "aurochs_cold", "aurochs_tame_cold", "humped_aurochs",
				"humped_aurochs_tame", "holstein")));
	}
}
