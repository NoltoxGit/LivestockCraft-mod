package fr.noltox.livestockcraft.network;

import fr.noltox.livestockcraft.LivestockCraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client-to-server notification that the rider pressed one of the rodeo movement keys.
 */
public record RodeoInputPayload(byte promptOrdinal) implements CustomPacketPayload {

	public static final Type<RodeoInputPayload> TYPE = new Type<>(LivestockCraft.id("rodeo_input"));

	public static final StreamCodec<RegistryFriendlyByteBuf, RodeoInputPayload> STREAM_CODEC =
		StreamCodec.composite(ByteBufCodecs.BYTE, RodeoInputPayload::promptOrdinal, RodeoInputPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
