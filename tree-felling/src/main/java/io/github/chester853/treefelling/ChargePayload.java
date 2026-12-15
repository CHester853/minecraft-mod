package io.github.chester853.treefelling;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server tells the client what the ring shows: taps so far, or ticks left while armed. */
public record ChargePayload(int taps, int armedTicksLeft) implements CustomPacketPayload {
	public static final Type<ChargePayload> TYPE =
			new Type<>(Identifier.fromNamespaceAndPath(TreeFellingMod.MOD_ID, "charge"));
	public static final StreamCodec<ByteBuf, ChargePayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, ChargePayload::taps,
			ByteBufCodecs.VAR_INT, ChargePayload::armedTicksLeft,
			ChargePayload::new);

	@Override
	public Type<ChargePayload> type() {
		return TYPE;
	}
}
