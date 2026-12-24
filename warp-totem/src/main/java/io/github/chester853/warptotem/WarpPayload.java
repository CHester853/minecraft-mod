package io.github.chester853.warptotem;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client asks to warp from {@code source} to {@code target} (lower-half positions); the server re-checks everything. */
public record WarpPayload(BlockPos source, BlockPos target) implements CustomPacketPayload {
	public static final Type<WarpPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(WarpTotemMod.MOD_ID, "warp"));
	public static final StreamCodec<ByteBuf, WarpPayload> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, WarpPayload::source,
			BlockPos.STREAM_CODEC, WarpPayload::target,
			WarpPayload::new);

	@Override
	public Type<WarpPayload> type() {
		return TYPE;
	}
}
