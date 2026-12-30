package fr.noltox.livestockcraft.compat.jade;

import fr.noltox.livestockcraft.block.MilkCanBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/** Jade plugin: found by the {@code jade} entrypoint on Fabric and by its annotation on NeoForge. */
@WailaPlugin
public class LivestockCraftJadePlugin implements IWailaPlugin {

	@Override
	public void registerClient(IWailaClientRegistration registration) {
		registration.registerBlockComponent(MilkCanJadeProvider.INSTANCE, MilkCanBlock.class);
	}
}
