package fr.noltox.livestockcraft.client.render.pig;

import fr.noltox.livestockcraft.entity.pig.PigEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class PigRenderer extends GeoEntityRenderer<PigEntity> {
	public PigRenderer(EntityRendererProvider.Context context) {
		super(context, new PigModel());
		// Same shadow as the vanilla pig.
		this.shadowRadius = 0.5F;
	}
}
