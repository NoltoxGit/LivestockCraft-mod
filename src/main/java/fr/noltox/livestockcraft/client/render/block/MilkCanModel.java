package fr.noltox.livestockcraft.client.render.block;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.block.MilkCanBlock;
import fr.noltox.livestockcraft.block.MilkCanBlockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;

/**
 * GeckoLib model for {@link MilkCanBlockEntity}: {@code geo/block/milk_can.geo.json} with a texture per milk. An empty
 * can is open; a full can shows a grey (vanilla), blue (cold) or brown (warm) band.
 */
public class MilkCanModel extends DefaultedBlockGeoModel<MilkCanBlockEntity> {

	private final ResourceLocation open = texture("milk_can_open");
	private final ResourceLocation vanilla = texture("milk_can");
	private final ResourceLocation cold = texture("milk_can_cold");
	private final ResourceLocation warm = texture("milk_can_warm");

	public MilkCanModel() {
		super(LivestockCraft.id("milk_can"));
	}

	private ResourceLocation texture(String name) {
		return buildFormattedTexturePath(LivestockCraft.id(name));
	}

	@Override
	public ResourceLocation getTextureResource(MilkCanBlockEntity animatable) {
		return switch (animatable.getBlockState().getValue(MilkCanBlock.MILK)) {
			case EMPTY -> open;
			case VANILLA -> vanilla;
			case COLD -> cold;
			case WARM -> warm;
		};
	}
}
