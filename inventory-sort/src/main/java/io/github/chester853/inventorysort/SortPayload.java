package io.github.chester853.inventorysort;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client asks the server to sort one section of the open screen. */
public record SortPayload(boolean playerInventory) implements CustomPacketPayload {
	public static final Type<SortPayload> TYPE =
			new Type<>(Identifier.fromNamespaceAndPath(InventorySortMod.MOD_ID, "sort"));
	public static final StreamCodec<ByteBuf, SortPayload> STREAM_CODEC =
			StreamCodec.composite(ByteBufCodecs.BOOL, SortPayload::playerInventory, SortPayload::new);

	@Override
	public Type<SortPayload> type() {
		return TYPE;
	}
}
