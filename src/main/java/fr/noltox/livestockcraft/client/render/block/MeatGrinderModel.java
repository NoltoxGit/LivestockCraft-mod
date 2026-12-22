package fr.noltox.livestockcraft.client.render.block;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.block.MeatGrinderBlockEntity;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;

/**
 * GeckoLib model for {@link MeatGrinderBlockEntity}, resolving {@code geo/block/meat_grinder.geo.json},
 * {@code textures/block/meat_grinder.png}, and {@code animations/block/meat_grinder.animation.json}.
 */
public class MeatGrinderModel extends DefaultedBlockGeoModel<MeatGrinderBlockEntity> {

	public MeatGrinderModel() {
		super(LivestockCraft.id("meat_grinder"));
	}
}
