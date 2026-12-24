package io.github.chester853.mapdistance;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server tells the client which map target the player is holding. An empty label means none. */
public record TargetPayload(String label, double x, double z) implements CustomPacketPayload {
	public static final TargetPayload NONE = new TargetPayload("", 0, 0);

	public static final Type<TargetPayload> TYPE =
			new Type<>(Identifier.fromNamespaceAndPath(MapDistanceMod.MOD_ID, "target"));
	public static final StreamCodec<ByteBuf, TargetPayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, TargetPayload::label,
			ByteBufCodecs.DOUBLE, TargetPayload::x,
			ByteBufCodecs.DOUBLE, TargetPayload::z,
			TargetPayload::new);

	@Override
	public Type<TargetPayload> type() {
		return TYPE;
	}
}
