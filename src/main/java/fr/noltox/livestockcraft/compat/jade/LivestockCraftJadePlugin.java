package fr.noltox.livestockcraft.compat.jade;

import fr.noltox.livestockcraft.block.EggLayingBlock;
import fr.noltox.livestockcraft.block.EggLayingBlockEntity;
import fr.noltox.livestockcraft.block.MilkCanBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/** Jade plugin: found by the {@code jade} entrypoint on Fabric and by its annotation on NeoForge. */
@WailaPlugin
public class LivestockCraftJadePlugin implements IWailaPlugin {

	@Override
	public void register(IWailaCommonRegistration registration) {
		registration.registerBlockDataProvider(ChickenEggsJadeProvider.INSTANCE, EggLayingBlockEntity.class);
	}

	@Override
	public void registerClient(IWailaClientRegistration registration) {
		registration.registerEntityComponent(PigJadeProvider.INSTANCE, fr.noltox.livestockcraft.entity.pig.PigEntity.class);
		registration.registerBlockComponent(MilkCanJadeProvider.INSTANCE, MilkCanBlock.class);
		registration.registerBlockComponent(ChickenEggsJadeProvider.INSTANCE, EggLayingBlock.class);
	}
}
