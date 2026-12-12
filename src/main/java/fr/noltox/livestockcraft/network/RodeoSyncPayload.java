package fr.noltox.livestockcraft.network;

import fr.noltox.livestockcraft.LivestockCraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server-to-client state synchronization for an active or ending rodeo ride.
 */
public record RodeoSyncPayload(
	byte event,
	int bovineId,
	int elapsedMs,
	int bestTimeMs,
	boolean newRecord,
	float grip,
	float gripDrainPerSec,
	byte promptOrdinal,
	int promptWindowMs,
	int promptRemainingMs,
	int combo
) implements CustomPacketPayload {

	public static final byte EVENT_UPDATE = 0;
	public static final byte EVENT_HIT = 1;
	public static final byte EVENT_MISS = 2;
	public static final byte EVENT_END_BUCKED = 3;
	public static final byte EVENT_END_CANCELLED = 4;

	public static final Type<RodeoSyncPayload> TYPE = new Type<>(LivestockCraft.id("rodeo_sync"));

	public static final StreamCodec<RegistryFriendlyByteBuf, RodeoSyncPayload> STREAM_CODEC =
		StreamCodec.ofMember(RodeoSyncPayload::write, RodeoSyncPayload::read);

	public static RodeoSyncPayload update(
		byte event,
		int bovineId,
		int elapsedMs,
		int bestTimeMs,
		float grip,
		float gripDrainPerSec,
		byte promptOrdinal,
		int promptWindowMs,
		int promptRemainingMs,
		int combo
	) {
		return new RodeoSyncPayload(
			event, bovineId, elapsedMs, bestTimeMs, false, grip, gripDrainPerSec, promptOrdinal, promptWindowMs, promptRemainingMs, combo);
	}

	public static RodeoSyncPayload endBucked(int bovineId, int elapsedMs, int bestTimeMs, boolean newRecord) {
		return new RodeoSyncPayload(EVENT_END_BUCKED, bovineId, elapsedMs, bestTimeMs, newRecord, 0.0F, 0.0F, (byte) -1, 0, 0, 0);
	}

	public static RodeoSyncPayload endCancelled(int bovineId) {
		return new RodeoSyncPayload(EVENT_END_CANCELLED, bovineId, 0, 0, false, 0.0F, 0.0F, (byte) -1, 0, 0, 0);
	}

	private void write(RegistryFriendlyByteBuf buf) {
		buf.writeByte(event);
		buf.writeVarInt(bovineId);
		buf.writeVarInt(elapsedMs);
		buf.writeVarInt(bestTimeMs);
		buf.writeBoolean(newRecord);
		buf.writeFloat(grip);
		buf.writeFloat(gripDrainPerSec);
		buf.writeByte(promptOrdinal);
		buf.writeVarInt(promptWindowMs);
		buf.writeVarInt(promptRemainingMs);
		buf.writeVarInt(combo);
	}

	private static RodeoSyncPayload read(RegistryFriendlyByteBuf buf) {
		return new RodeoSyncPayload(
			buf.readByte(),
			buf.readVarInt(),
			buf.readVarInt(),
			buf.readVarInt(),
			buf.readBoolean(),
			buf.readFloat(),
			buf.readFloat(),
			buf.readByte(),
			buf.readVarInt(),
			buf.readVarInt(),
			buf.readVarInt()
		);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
