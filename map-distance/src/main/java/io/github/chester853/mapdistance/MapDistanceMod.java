package io.github.chester853.mapdistance;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.MapDecorations;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public class MapDistanceMod implements ModInitializer {
	public static final String MOD_ID = "map-distance";

	/** Last payload sent to each player, so we only send on change. Server thread only. */
	private static final Map<UUID, TargetPayload> lastSent = new HashMap<>();

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.clientboundPlay().register(TargetPayload.TYPE, TargetPayload.STREAM_CODEC);
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> lastSent.remove(handler.getPlayer().getUUID()));
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				TargetPayload now = held(player, InteractionHand.MAIN_HAND)
						.or(() -> held(player, InteractionHand.OFF_HAND))
						.orElse(TargetPayload.NONE);
				if (!now.equals(lastSent.get(player.getUUID())) && ServerPlayNetworking.canSend(player, TargetPayload.TYPE)) {
					ServerPlayNetworking.send(player, now);
					lastSent.put(player.getUUID(), now);
				}
			}
		});
	}

	/** The treasure or camp target of the map in this hand, if it belongs to the player's current dimension. */
	private static Optional<TargetPayload> held(ServerPlayer player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.has(DataComponents.MAP_ID)) return Optional.empty();
		MapItemSavedData data = MapItem.getSavedData(stack, player.level());
		if (data == null || data.dimension != player.level().dimension()) return Optional.empty();
		int id = stack.get(DataComponents.MAP_ID).id();
		return Target.pick(stack.getOrDefault(DataComponents.MAP_DECORATIONS, MapDecorations.EMPTY).decorations().values(),
				player.getX(), player.getZ()).map(t -> new TargetPayload(id, t.label(), t.x(), t.z()));
	}
}
