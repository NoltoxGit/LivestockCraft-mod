package fr.noltox.livestockcraft.platform.fabric;

//? if fabric {

import dev.kikugie.fletching_table.annotation.fabric.Entrypoint;
import fr.noltox.livestockcraft.LivestockCraft;
import net.fabricmc.api.ModInitializer;

@Entrypoint("main")
public class FabricEntrypoint implements ModInitializer {

	@Override
	public void onInitialize() {
		LivestockCraft.onInitialize();
	}
}
//?}
