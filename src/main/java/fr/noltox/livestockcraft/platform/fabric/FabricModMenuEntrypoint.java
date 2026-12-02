package fr.noltox.livestockcraft.platform.fabric;

//? if fabric {

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import fr.noltox.livestockcraft.client.LivestockCraftConfigScreen;

// Called by Mod Menu only (the "modmenu" entrypoint), so the mod still runs without Mod Menu installed.
public class FabricModMenuEntrypoint implements ModMenuApi {

	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return LivestockCraftConfigScreen::new;
	}
}
//?}
