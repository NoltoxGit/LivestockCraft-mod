package fr.noltox.livestockcraft.client.render.block;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.block.ElectricMeatGrinderBlockEntity;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;

/**
 * GeckoLib model for {@link ElectricMeatGrinderBlockEntity}, resolving {@code geo/block/electric_meat_grinder.geo.json},
 * {@code textures/block/electric_meat_grinder.png}, and {@code animations/block/electric_meat_grinder.animation.json}.
 */
public class ElectricMeatGrinderModel extends DefaultedBlockGeoModel<ElectricMeatGrinderBlockEntity> {

	public ElectricMeatGrinderModel() {
		super(LivestockCraft.id("electric_meat_grinder"));
	}
}
