package io.github.chester853.treefelling;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;

public class TreeFellingMod implements ModInitializer {
	public static final String MOD_ID = "tree-felling";

	/** Entity equality is by entity id, and a respawned player keeps its id, so death is reset explicitly below. */
	private static final Map<ServerPlayer, Charge> CHARGES = new WeakHashMap<>();
	private static final Map<ServerPlayer, Boolean> LAST_SHIFT = new WeakHashMap<>();
	/** Each extra log fires the break event again; this stops it from starting a nested felling. */
	private static boolean felling;
	private static long now;

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.clientboundPlay().register(ChargePayload.TYPE, ChargePayload.STREAM_CODEC);

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			now = server.getTickCount();
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				if (player.isSpectator() || player.isDeadOrDying()) continue;
				Charge charge = CHARGES.computeIfAbsent(player, p -> new Charge());
				// Raw sneak key from the client, not the crouch pose.
				boolean shift = player.getLastClientInput().shift();
				boolean changed = false;
				if (shift && !LAST_SHIFT.getOrDefault(player, false)) {
					changed = charge.press(now, isAxe(player.getMainHandItem()));
				}
				LAST_SHIFT.put(player, shift);
				if (charge.tick(now) | changed) send(player, charge);
			}
		});

		// Dying clears the charge; the new Charge's first tick then clears the client's ring.
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			if (!alive) CHARGES.remove(newPlayer);
		});

		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (felling || !(player instanceof ServerPlayer sp) || !TreeFinder.isLog(state)) return;
			Charge charge = CHARGES.get(sp);
			if (charge == null || !charge.armed(now) || !isAxe(sp.getMainHandItem())) return;
			List<BlockPos> logs = TreeFinder.find(pos,
					p -> TreeFinder.isLog(level.getBlockState(p)),
					p -> TreeFinder.isNaturalLeaf(level.getBlockState(p)));
			if (logs.isEmpty()) return;
			if (fell(sp, logs) > 0) {
				charge.consume();
				send(sp, charge);
			}
		});
	}

	/** Breaks logs nearest first as the player would, stopping before the axe would break. */
	private static int fell(ServerPlayer player, List<BlockPos> logs) {
		int broken = 0;
		felling = true;
		try {
			for (BlockPos p : logs) {
				ItemStack axe = player.getMainHandItem();
				if (!isAxe(axe)) break;
				if (!player.hasInfiniteMaterials() && axe.isDamageableItem()
						&& axe.getMaxDamage() - axe.getDamageValue() <= 1) break;
				if (player.gameMode.destroyBlock(p)) broken++;
			}
		} finally {
			felling = false;
		}
		return broken;
	}

	private static boolean isAxe(ItemStack stack) {
		return stack.is(ItemTags.AXES);
	}

	private static void send(ServerPlayer player, Charge charge) {
		if (ServerPlayNetworking.canSend(player, ChargePayload.TYPE)) {
			ServerPlayNetworking.send(player, new ChargePayload(charge.taps(), charge.armedTicksLeft(now)));
		}
	}
}
