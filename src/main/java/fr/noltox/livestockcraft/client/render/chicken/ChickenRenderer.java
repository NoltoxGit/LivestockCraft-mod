package fr.noltox.livestockcraft.client.render.chicken;

import fr.noltox.livestockcraft.entity.chicken.ChickenEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ChickenRenderer extends GeoEntityRenderer<ChickenEntity> {

	public ChickenRenderer(EntityRendererProvider.Context context) {
		super(context, new ChickenModel());
		// Same shadow as the vanilla chicken.
		this.shadowRadius = 0.3F;
	}
}
