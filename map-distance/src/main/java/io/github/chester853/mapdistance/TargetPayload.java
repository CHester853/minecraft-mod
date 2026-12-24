package io.github.chester853.mapdistance;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.maps.MapId;

/** Server tells the client which map (by id) and target the player is holding. An empty label means none. */
public record TargetPayload(int mapId, String label, double x, double z) implements CustomPacketPayload {
	public static final TargetPayload NONE = new TargetPayload(-1, "", 0, 0);

	public static final Type<TargetPayload> TYPE =
			new Type<>(Identifier.fromNamespaceAndPath(MapDistanceMod.MOD_ID, "target"));
	public static final StreamCodec<ByteBuf, TargetPayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, TargetPayload::mapId,
			ByteBufCodecs.STRING_UTF8, TargetPayload::label,
			ByteBufCodecs.DOUBLE, TargetPayload::x,
			ByteBufCodecs.DOUBLE, TargetPayload::z,
			TargetPayload::new);

	/** True while the map this target came from is still in a hand; null means that hand holds no map. */
	public boolean heldIn(MapId main, MapId off) {
		return !label.isEmpty() && (main != null && main.id() == mapId || off != null && off.id() == mapId);
	}

	@Override
	public Type<TargetPayload> type() {
		return TYPE;
	}
}
