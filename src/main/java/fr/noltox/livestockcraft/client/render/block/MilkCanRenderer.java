package fr.noltox.livestockcraft.client.render.block;

import fr.noltox.livestockcraft.block.MilkCanBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

/** Renders the Milk Can, turned to its facing by GeckoLib. */
public class MilkCanRenderer extends GeoBlockRenderer<MilkCanBlockEntity> {

	public MilkCanRenderer(BlockEntityRendererProvider.Context context) {
		super(new MilkCanModel());
	}
}
