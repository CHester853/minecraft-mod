package io.github.chester853.warptotem;

import java.util.List;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server opens the destination menu at {@code source}. Greyed states are a hint; the server re-checks on warp. */
public record OpenMenuPayload(BlockPos source, String sourceName, List<Row> rows) implements CustomPacketPayload {
	public enum Status { OK, TOO_HUNGRY, BLOCKED }

	public record Row(BlockPos pos, String name, int distance, int drumsticks, Status status) {
		public static final StreamCodec<ByteBuf, Row> STREAM_CODEC = StreamCodec.composite(
				BlockPos.STREAM_CODEC, Row::pos,
				ByteBufCodecs.stringUtf8(Route.MAX_NAME * 4), Row::name,
				ByteBufCodecs.VAR_INT, Row::distance,
				ByteBufCodecs.VAR_INT, Row::drumsticks,
				ByteBufCodecs.idMapper(i -> Status.values()[i], Status::ordinal), Row::status,
				Row::new);
	}

	public static final Type<OpenMenuPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(WarpTotemMod.MOD_ID, "open_menu"));
	public static final StreamCodec<ByteBuf, OpenMenuPayload> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, OpenMenuPayload::source,
			ByteBufCodecs.stringUtf8(Route.MAX_NAME * 4), OpenMenuPayload::sourceName,
			Row.STREAM_CODEC.apply(ByteBufCodecs.list()), OpenMenuPayload::rows,
			OpenMenuPayload::new);

	@Override
	public Type<OpenMenuPayload> type() {
		return TYPE;
	}
}
