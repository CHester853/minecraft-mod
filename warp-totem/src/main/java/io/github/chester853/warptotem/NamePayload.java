package io.github.chester853.warptotem;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client sends the name it typed for the totem at {@code lower}; the server re-checks everything. */
public record NamePayload(BlockPos lower, String name) implements CustomPacketPayload {
	public static final Type<NamePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(WarpTotemMod.MOD_ID, "name"));
	public static final StreamCodec<ByteBuf, NamePayload> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, NamePayload::lower,
			ByteBufCodecs.stringUtf8(Route.MAX_NAME * 4), NamePayload::name,
			NamePayload::new);

	@Override
	public Type<NamePayload> type() {
		return TYPE;
	}
}
