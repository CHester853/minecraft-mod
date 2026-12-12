package io.github.chester853.autorefill;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class AutoRefillMod implements ModInitializer {
	/** What a hand slot held at the end of the last tick, and how often that item had been used or broken. */
	private record Held(int slot, ItemStack stack, int uses) {}

	private static final Map<ServerPlayer, Held[]> LAST = new WeakHashMap<>();

	@Override
	public void onInitialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> server.getPlayerList().getPlayers().forEach(AutoRefillMod::tick));
	}

	private static void tick(ServerPlayer player) {
		Inventory inv = player.getInventory();
		Held[] last = LAST.get(player);
		if (last != null && !player.isSpectator() && player.isAlive()) {
			for (Held h : last) refill(player, inv, h);
		}
		LAST.put(player, new Held[] { held(player, inv, inv.getSelectedSlot()), held(player, inv, Inventory.SLOT_OFFHAND) });
	}

	private static Held held(ServerPlayer player, Inventory inv, int slot) {
		ItemStack stack = inv.getItem(slot);
		return new Held(slot, stack.copy(), uses(player, stack));
	}

	// The game bumps these stats when an item is placed, eaten, thrown or broken, but not when it is dropped or moved.
	private static int uses(ServerPlayer player, ItemStack stack) {
		if (stack.isEmpty()) return 0;
		return player.getStats().getValue(Stats.ITEM_USED, stack.getItem())
				+ player.getStats().getValue(Stats.ITEM_BROKEN, stack.getItem());
	}

	private static void refill(ServerPlayer player, Inventory inv, Held h) {
		if (h.stack().isEmpty() || !inv.getItem(h.slot()).isEmpty() || uses(player, h.stack()) == h.uses()) return;
		List<ItemStack> slots = new ArrayList<>(Inventory.INVENTORY_SIZE);
		for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) slots.add(inv.getItem(i));
		slots.set(inv.getSelectedSlot(), ItemStack.EMPTY); // never steal the main-hand stack to refill the offhand
		int from = Refill.pick(slots, h.stack());
		if (from >= 0) inv.setItem(h.slot(), inv.removeItemNoUpdate(from));
	}
}
