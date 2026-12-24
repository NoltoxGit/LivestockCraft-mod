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
 * Closed-eye texture of an animal: its open-eye texture with the eyelid pixels of its species' {@code eyelids.json}
 * painted on, so no second PNG is needed per skin. Reloaded with the resources, so resource packs can change both files.
 */
public class EyelidTexture extends SimpleTexture {

	/** Eyelids by texture name: {@code {"aurochs": {"#46342F": [[57, 8], [62, 8]]}}}. */
	private final ResourceLocation eyelids;
	private final String name;

	/**
	 * @param species folder in {@code textures/entity/}, e.g. {@code bovine}
	 * @param name    texture name in that folder, without extension, e.g. {@code aurochs_baby}
	 */
	public EyelidTexture(ResourceLocation openEyes, String species, String name) {
		super(openEyes);
		this.eyelids = LivestockCraft.id("textures/entity/" + species + "/eyelids.json");
		this.name = name;
	}

	// The image belongs to the returned TextureImage. A broken resource pack must not crash the game.
	@Override
	@SuppressWarnings({"PMD.CloseResource", "PMD.AvoidCatchingGenericException"})
	protected TextureImage getTextureImage(ResourceManager resourceManager) {
		TextureImage texture = super.getTextureImage(resourceManager);
		try (Reader reader = resourceManager.openAsReader(eyelids)) {
			NativeImage image = texture.getImage();
			for (int[] pixel : Eyelids.pixels(JsonParser.parseReader(reader).getAsJsonObject(), name)) {
				if (pixel[0] < image.getWidth() && pixel[1] < image.getHeight()) {
					image.setPixelRGBA(pixel[0], pixel[1], pixel[2]);
				}
			}
		} catch (IOException | RuntimeException e) {
			// The open eyes stay: better than the missing texture.
			LivestockCraft.LOGGER.warn("Could not paint the eyelids of {} from {}", name, eyelids, e);
		}
		return texture;
	}
}
