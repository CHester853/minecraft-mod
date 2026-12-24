package io.github.chester853.warptotem;

import java.util.List;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server asks the client to open the name screen; {@code taken} is the other totems' names in this dimension. */
public record OpenNamePayload(BlockPos lower, String current, List<String> taken) implements CustomPacketPayload {
	public static final Type<OpenNamePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(WarpTotemMod.MOD_ID, "open_name"));
	public static final StreamCodec<ByteBuf, OpenNamePayload> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, OpenNamePayload::lower,
			ByteBufCodecs.stringUtf8(Route.MAX_NAME * 4), OpenNamePayload::current,
			ByteBufCodecs.stringUtf8(Route.MAX_NAME * 4).apply(ByteBufCodecs.list()), OpenNamePayload::taken,
			OpenNamePayload::new);

	@Override
	public Type<OpenNamePayload> type() {
		return TYPE;
	}
}
