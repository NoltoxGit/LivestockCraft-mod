package fr.noltox.livestockcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import org.junit.jupiter.api.Test;

class EyelidsTest {

	private static JsonObject json(String text) {
		return JsonParser.parseString(text).getAsJsonObject();
	}

	@Test
	void readsPixelsWithTheirColorInAbgrOrder() {
		List<int[]> pixels = Eyelids.pixels(json("{\"cow\": {\"#112233\": [[1, 2], [3, 4]]}}"), "cow");
		assertEquals(2, pixels.size());
		assertArrayEquals(new int[] {1, 2, 0xFF332211}, pixels.get(0));
		assertArrayEquals(new int[] {3, 4, 0xFF332211}, pixels.get(1));
	}

	@Test
	void textureWithoutEntryKeepsItsOpenEyes() {
		assertEquals(List.of(), Eyelids.pixels(json("{\"cow\": {}}"), "calf"));
	}

	@Test
	void rejectsBadColorsAndNegativePixels() {
		assertThrows(IllegalArgumentException.class, () -> Eyelids.pixels(json("{\"cow\": {\"112233\": [[1, 2]]}}"), "cow"));
		assertThrows(IllegalArgumentException.class, () -> Eyelids.pixels(json("{\"cow\": {\"#11223G\": [[1, 2]]}}"), "cow"));
		assertThrows(IllegalArgumentException.class, () -> Eyelids.pixels(json("{\"cow\": {\"#112233\": [[-1, 2]]}}"), "cow"));
	}
}
