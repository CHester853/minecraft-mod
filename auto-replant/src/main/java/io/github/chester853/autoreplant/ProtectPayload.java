package io.github.chester853.autoreplant;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Young-crop protection setting. Server to client: the saved value. Client to server: the new value. */
public record ProtectPayload(boolean on) implements CustomPacketPayload {
	public static final Type<ProtectPayload> TYPE =
			new Type<>(Identifier.fromNamespaceAndPath(AutoReplantMod.MOD_ID, "protect"));
	public static final StreamCodec<ByteBuf, ProtectPayload> STREAM_CODEC =
			StreamCodec.composite(ByteBufCodecs.BOOL, ProtectPayload::on, ProtectPayload::new);

	@Override
	public Type<ProtectPayload> type() {
		return TYPE;
	}
}
