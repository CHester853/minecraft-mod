package io.github.chester853.inventorysort;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client asks the server to quick-deposit the main inventory into the open container. */
public record DepositPayload() implements CustomPacketPayload {
	public static final Type<DepositPayload> TYPE =
			new Type<>(Identifier.fromNamespaceAndPath(InventorySortMod.MOD_ID, "deposit"));
	public static final StreamCodec<ByteBuf, DepositPayload> STREAM_CODEC = StreamCodec.unit(new DepositPayload());

	@Override
	public Type<DepositPayload> type() {
		return TYPE;
	}
}
