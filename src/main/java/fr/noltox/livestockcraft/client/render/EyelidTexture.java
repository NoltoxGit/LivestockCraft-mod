package fr.noltox.livestockcraft.client.render;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import fr.noltox.livestockcraft.LivestockCraft;
import java.io.IOException;
import java.io.Reader;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Closed-eye texture of a bovine: its open-eye texture with the eyelid pixels of {@code eyelids.json} painted on, so
 * no second PNG is needed per skin. Reloaded with the resources, so resource packs can change both files.
 */
public class EyelidTexture extends SimpleTexture {

	/** Eyelids by texture name: {@code {"aurochs": {"#46342F": [[57, 8], [62, 8]]}}}. */
	static final ResourceLocation EYELIDS = LivestockCraft.id("textures/entity/bovine/eyelids.json");

	private final String name;

	/** @param name texture name in {@code textures/entity/bovine/}, without extension, e.g. {@code aurochs_baby} */
	public EyelidTexture(ResourceLocation openEyes, String name) {
		super(openEyes);
		this.name = name;
	}

	// The image belongs to the returned TextureImage. A broken resource pack must not crash the game.
	@Override
	@SuppressWarnings({"PMD.CloseResource", "PMD.AvoidCatchingGenericException"})
	protected TextureImage getTextureImage(ResourceManager resourceManager) {
		TextureImage texture = super.getTextureImage(resourceManager);
		try (Reader reader = resourceManager.openAsReader(EYELIDS)) {
			NativeImage image = texture.getImage();
			for (int[] pixel : Eyelids.pixels(JsonParser.parseReader(reader).getAsJsonObject(), name)) {
				if (pixel[0] < image.getWidth() && pixel[1] < image.getHeight()) {
					image.setPixelRGBA(pixel[0], pixel[1], pixel[2]);
				}
			}
		} catch (IOException | RuntimeException e) {
			// The open eyes stay: better than the missing texture.
			LivestockCraft.LOGGER.warn("Could not paint the eyelids of {} from {}", name, EYELIDS, e);
		}
		return texture;
	}
}
