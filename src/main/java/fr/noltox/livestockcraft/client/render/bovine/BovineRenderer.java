package fr.noltox.livestockcraft.client.render.bovine;

import fr.noltox.livestockcraft.entity.bovine.BovineEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BovineRenderer extends GeoEntityRenderer<BovineEntity> {

	// GeckoLib registers render layers in the renderer constructor.
	@SuppressWarnings("PMD.ConstructorCallsOverridableMethod")
	public BovineRenderer(EntityRendererProvider.Context context) {
		super(context, new BovineModel());
		addRenderLayer(new BovineAccessoryLayer(this));
		// Same shadow as the vanilla cow. Babies are scaled down by GeckoLib through the vanilla age scale.
		this.shadowRadius = 0.7F;
	}
}
