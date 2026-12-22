package fr.noltox.livestockcraft.network;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.entity.bovine.BovineEntity;
import fr.noltox.livestockcraft.rodeo.RodeoPrompt;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * Common networking registration and client-handler bridge. Client-only classes never enter this class directly.
 */
public final class ModNetworking {

	private static Consumer<RodeoSyncPayload> rodeoSyncHandler = payload -> {
	};
	private static Consumer<CustomPacketPayload> clientSender = payload -> {
	};

	private ModNetworking() {
	}

	/** Registers client-side receive/send callbacks once from client initialization. */
	public static void setClientHandlers(Consumer<RodeoSyncPayload> syncHandler, Consumer<CustomPacketPayload> sender) {
		rodeoSyncHandler = syncHandler;
		clientSender = sender;
	}

	/** Registers play payloads on the active loader. Must be called during mod initialization. */
	public static void init() {
		LivestockCraft.xplat().registerS2CPayload(
			RodeoSyncPayload.TYPE,
			RodeoSyncPayload.STREAM_CODEC,
			ModNetworking::handleRodeoSync
		);
		LivestockCraft.xplat().registerC2SPayload(
			RodeoInputPayload.TYPE,
			RodeoInputPayload.STREAM_CODEC,
			ModNetworking::handleRodeoInput
		);
	}

	public static void handleRodeoSync(RodeoSyncPayload payload) {
		rodeoSyncHandler.accept(payload);
	}

	public static void sendRodeoSync(ServerPlayer player, RodeoSyncPayload payload) {
		LivestockCraft.xplat().sendToPlayer(player, payload);
	}

	public static void sendRodeoInput(RodeoPrompt prompt) {
		clientSender.accept(new RodeoInputPayload(prompt.id()));
	}

	private static void handleRodeoInput(RodeoInputPayload payload, ServerPlayer player) {
		RodeoPrompt prompt = RodeoPrompt.fromId(payload.promptOrdinal());
		if (prompt == null) {
			return;
		}
		if (player.getVehicle() instanceof BovineEntity bovine) {
			bovine.handleRodeoInput(player, prompt);
		}
	}
}
