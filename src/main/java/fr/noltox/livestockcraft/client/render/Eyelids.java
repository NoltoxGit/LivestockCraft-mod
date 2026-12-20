package fr.noltox.livestockcraft.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Reads {@code eyelids.json} for {@link EyelidTexture}. Pure logic, without Minecraft classes, so it can be unit tested. */
final class Eyelids {

	private Eyelids() {
	}

	/**
	 * Eyelid pixels of a texture, as {x, y, color} with the color in the ABGR order of Minecraft's {@code NativeImage}. None when
	 * the texture has no entry.
	 */
	static List<int[]> pixels(JsonObject eyelids, String name) {
		List<int[]> pixels = new ArrayList<>();
		if (!eyelids.has(name)) {
			return pixels;
		}
		for (Map.Entry<String, JsonElement> color : eyelids.getAsJsonObject(name).entrySet()) {
			String hex = color.getKey();
			if (!hex.matches("#\\p{XDigit}{6}")) {
				throw new IllegalArgumentException("Bad eyelid color " + hex + " of " + name + ", expected #RRGGBB");
			}
			int rgb = Integer.parseInt(hex.substring(1), 16);
			int abgr = 0xFF000000 | ((rgb & 0xFF) << 16) | (rgb & 0xFF00) | ((rgb >> 16) & 0xFF);
			for (JsonElement position : color.getValue().getAsJsonArray()) {
				JsonArray xy = position.getAsJsonArray();
				int x = xy.get(0).getAsInt();
				int y = xy.get(1).getAsInt();
				if (x < 0 || y < 0) {
					throw new IllegalArgumentException("Bad eyelid pixel " + xy + " of " + name);
				}
				pixels.add(new int[] {x, y, abgr});
			}
		}
		return pixels;
	}
}
