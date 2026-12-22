package fr.noltox.livestockcraft.platform.neoforge;

//? if neoforge {

/*import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.client.LivestockCraftClient;
import fr.noltox.livestockcraft.client.LivestockCraftConfigScreen;
import fr.noltox.livestockcraft.client.RodeoClientState;
import fr.noltox.livestockcraft.client.RodeoHud;
import fr.noltox.livestockcraft.client.RodeoKeyMappings;
import fr.noltox.livestockcraft.network.ModNetworking;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

// The bus is required on the oldest supported NeoForge: only later builds find it from the event types.
@EventBusSubscriber(modid = LivestockCraft.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class NeoforgeClientEventSubscriber {
	@SubscribeEvent
	@SuppressWarnings("FutureReturnValueIgnored") // FML runs enqueued work after parallel client setup.
	public static void onClientSetup(final FMLClientSetupEvent event) {
		LivestockCraft.onInitializeClient();
		event.enqueueWork(LivestockCraftClient::init);
		ModNetworking.setClientHandlers(RodeoClientState::onSync, PacketDistributor::sendToServer);
		NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class,
			tickEvent -> RodeoClientState.onClientTick(Minecraft.getInstance()));
		// Adds the "Config" button to this mod in NeoForge's built-in Mods screen.
		ModList.get().getModContainerById(LivestockCraft.MOD_ID).ifPresent(container -> container.registerExtensionPoint(
			IConfigScreenFactory.class, (mod, parent) -> new LivestockCraftConfigScreen(parent)));
	}

	@SubscribeEvent
	public static void onRegisterGuiLayers(final RegisterGuiLayersEvent event) {
		event.registerAbove(VanillaGuiLayers.EXPERIENCE_BAR, LivestockCraft.id("rodeo_bar"), RodeoHud::render);
	}

	@SubscribeEvent
	public static void onRegisterKeyMappings(final RegisterKeyMappingsEvent event) {
		RodeoKeyMappings.register(event::register);
	}

	@SubscribeEvent
	public static void onRegisterRenderers(final EntityRenderersEvent.RegisterRenderers event) {
		LivestockCraftClient.registerRenderers(event::registerEntityRenderer);
		LivestockCraftClient.registerBlockEntityRenderers(event::registerBlockEntityRenderer);
	}

	@SubscribeEvent
	public static void onRegisterParticleProviders(final RegisterParticleProvidersEvent event) {
		LivestockCraftClient.registerParticles((type, provider) -> event.registerSpriteSet(type, provider::apply));
	}

	@SubscribeEvent
	public static void onRegisterMenuScreens(final RegisterMenuScreensEvent event) {
		LivestockCraftClient.registerMenuScreens(event::register);
	}
}
*///?}
