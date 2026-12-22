package io.github.chester853.deathwaypoint;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** Server tells the client where the waypoint is and what its timer shows. {@code ticksLeft} is -1 when unknown. */
public record WaypointPayload(int state, ResourceKey<Level> dimension, BlockPos pos, int ticksLeft, boolean paused)
		implements CustomPacketPayload {
	public static final int NONE = 0, ACTIVE = 1, RECOVERED = 2, LOST = 3;
	public static final WaypointPayload EMPTY = new WaypointPayload(NONE, Level.OVERWORLD, BlockPos.ZERO, -1, false);

	public static final Type<WaypointPayload> TYPE =
			new Type<>(Identifier.fromNamespaceAndPath(DeathWaypointMod.MOD_ID, "waypoint"));
	public static final StreamCodec<ByteBuf, WaypointPayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, WaypointPayload::state,
			ResourceKey.streamCodec(Registries.DIMENSION), WaypointPayload::dimension,
			BlockPos.STREAM_CODEC, WaypointPayload::pos,
			ByteBufCodecs.VAR_INT, WaypointPayload::ticksLeft,
			ByteBufCodecs.BOOL, WaypointPayload::paused,
			WaypointPayload::new);

	@Override
	public Type<WaypointPayload> type() {
		return TYPE;
	}
}
