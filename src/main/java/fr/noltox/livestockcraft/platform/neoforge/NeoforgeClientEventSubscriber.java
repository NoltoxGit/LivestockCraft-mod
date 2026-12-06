package fr.noltox.livestockcraft.platform.neoforge;

//? if neoforge {

/*import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.client.LivestockCraftClient;
import fr.noltox.livestockcraft.client.LivestockCraftConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@EventBusSubscriber(modid = LivestockCraft.MOD_ID, value = Dist.CLIENT)
public class NeoforgeClientEventSubscriber {
	@SubscribeEvent
	public static void onClientSetup(final FMLClientSetupEvent event) {
		LivestockCraft.onInitializeClient();
		LivestockCraftClient.init();
		// Adds the "Config" button to this mod in NeoForge's built-in Mods screen.
		ModList.get().getModContainerById(LivestockCraft.MOD_ID).ifPresent(container -> container.registerExtensionPoint(
			IConfigScreenFactory.class, (mod, parent) -> new LivestockCraftConfigScreen(parent)));
	}

	@SubscribeEvent
	public static void onRegisterRenderers(final EntityRenderersEvent.RegisterRenderers event) {
		LivestockCraftClient.registerRenderers(event::registerEntityRenderer);
	}

	@SubscribeEvent
	public static void onRegisterParticleProviders(final RegisterParticleProvidersEvent event) {
		LivestockCraftClient.registerParticles((type, provider) -> event.registerSpriteSet(type, provider::apply));
	}
}
*///?}
