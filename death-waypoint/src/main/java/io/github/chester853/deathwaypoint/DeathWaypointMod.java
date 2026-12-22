package io.github.chester853.deathwaypoint;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;

public class DeathWaypointMod implements ModInitializer {
	public static final String MOD_ID = "death-waypoint";
	/** Vanilla ItemEntity lifetime. */
	private static final int LIFETIME = 6000;

	/** Saved with the player, and copied to the respawned player so the waypoint outlives the death that made it. */
	public static final AttachmentType<Waypoint> WAYPOINT = AttachmentRegistry.create(
			Identifier.fromNamespaceAndPath(MOD_ID, "waypoint"),
			b -> b.persistent(Waypoint.CODEC).copyOnDeath());

	/** Item entities spawned while a player's death drops their inventory; null outside that window. Server thread only. */
	private static List<UUID> collecting;

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.clientboundPlay().register(WaypointPayload.TYPE, WaypointPayload.STREAM_CODEC);

		ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
			Entity.RemovalReason reason = entity.getRemovalReason();
			// Pickups and merges were already untracked by the mixin, so a destroyed item still tracked here is lost.
			if (entity instanceof ItemEntity item && reason != null && reason.shouldDestroy()) {
				forTracking(level.getServer(), item.getUUID(), Waypoint::lost);
			}
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 0) return;
			for (ServerPlayer player : server.getPlayerList().getPlayers()) refresh(server, player);
		});

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> refresh(server, handler.getPlayer()));
	}

	public static void startCollecting() {
		collecting = new ArrayList<>();
	}

	public static void collect(ItemEntity item) {
		if (collecting != null) collecting.add(item.getUUID());
	}

	/** A death that dropped nothing leaves the current waypoint alone. */
	public static void finishCollecting(ServerPlayer player) {
		List<UUID> items = collecting;
		collecting = null;
		if (items == null || items.isEmpty()) return;
		player.setAttached(WAYPOINT, new Waypoint(player.level().dimension(), player.blockPosition(), items));
	}

	public static void onPickedUp(ItemEntity item) {
		forTracking(item.level().getServer(), item.getUUID(), Waypoint::pickedUp);
	}

	// shortcut: a partial merge (from keeps some items) leaves the moved part untracked; track both if that shows up in play.
	public static void onMerged(ItemEntity from, ItemEntity into) {
		forTracking(from.level().getServer(), from.getUUID(), (w, id) -> w.merged(id, into.getUUID()));
	}

	private static void forTracking(MinecraftServer server, UUID id, BiConsumer<Waypoint, UUID> action) {
		if (server == null) return;
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			Waypoint w = player.getAttached(WAYPOINT);
			if (w != null && w.items().contains(id)) action.accept(w, id);
		}
	}

	private static void refresh(MinecraftServer server, ServerPlayer player) {
		Waypoint w = player.getAttached(WAYPOINT);
		if (w == null) {
			send(player, WaypointPayload.EMPTY);
			return;
		}
		ServerLevel level = server.getLevel(w.dimension());
		if (level != null) {
			for (UUID id : w.items()) {
				if (level.getEntity(id) instanceof ItemEntity item) {
					if (item.getAge() >= 0) {
						w.update(id, LIFETIME - item.getAge(), level.isPositionEntityTicking(item.blockPosition()));
					}
				} else {
					// Not found means its chunk isn't loaded: keep the last time, shown as paused.
					w.markUnloaded(id);
				}
			}
		}
		int state = switch (w.outcome()) {
			case ACTIVE -> WaypointPayload.ACTIVE;
			case RECOVERED -> WaypointPayload.RECOVERED;
			case LOST -> WaypointPayload.LOST;
		};
		send(player, new WaypointPayload(state, w.dimension(), w.pos(), w.ticksLeft(), w.paused()));
		if (state != WaypointPayload.ACTIVE) player.removeAttached(WAYPOINT);
	}

	private static void send(ServerPlayer player, WaypointPayload payload) {
		if (ServerPlayNetworking.canSend(player, WaypointPayload.TYPE)) ServerPlayNetworking.send(player, payload);
	}
}
