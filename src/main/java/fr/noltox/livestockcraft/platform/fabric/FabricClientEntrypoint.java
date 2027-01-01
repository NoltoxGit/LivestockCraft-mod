package fr.noltox.livestockcraft.platform.fabric;

//? if fabric {

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.client.LivestockCraftClient;
import fr.noltox.livestockcraft.client.RodeoClientState;
import fr.noltox.livestockcraft.client.RodeoHud;
import fr.noltox.livestockcraft.client.RodeoKeyMappings;
import fr.noltox.livestockcraft.network.ModNetworking;
import fr.noltox.livestockcraft.network.RodeoSyncPayload;
import fr.noltox.livestockcraft.registry.ModBlocks;
import dev.kikugie.fletching_table.annotation.fabric.Entrypoint;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

@Entrypoint("client")
public class FabricClientEntrypoint implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		LivestockCraft.onInitializeClient();
		LivestockCraftClient.init();
		BlockRenderLayerMap.INSTANCE.putBlocks(
			RenderType.cutout(), ModBlocks.CHICKEN_NEST.get(), ModBlocks.CHICKEN_COOP.get(), ModBlocks.PIG_TROUGH.get());
		ModNetworking.setClientHandlers(RodeoClientState::onSync, ClientPlayNetworking::send);
		ClientPlayNetworking.registerGlobalReceiver(RodeoSyncPayload.TYPE,
			(payload, context) -> context.client().execute(() -> RodeoClientState.onSync(payload)));
		ClientTickEvents.END_CLIENT_TICK.register(RodeoClientState::onClientTick);
		HudRenderCallback.EVENT.register(RodeoHud::render);
		RodeoKeyMappings.register(KeyBindingHelper::registerKeyBinding);
		LivestockCraftClient.registerRenderers(EntityRendererRegistry::register);
		LivestockCraftClient.registerBlockEntityRenderers(BlockEntityRenderers::register);
		LivestockCraftClient.registerParticles(
			(type, provider) -> ParticleFactoryRegistry.getInstance().register(type, provider::apply));
		LivestockCraftClient.registerMenuScreens(MenuScreens::register);
	}

}
//?}
