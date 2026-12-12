package io.github.chester853.inventorysort;

import java.util.List;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class InventorySortMod implements ModInitializer {
	public static final String MOD_ID = "inventory-sort";

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.serverboundPlay().register(SortPayload.TYPE, SortPayload.STREAM_CODEC);
		// Fabric runs play-payload handlers on the server thread.
		ServerPlayNetworking.registerGlobalReceiver(SortPayload.TYPE,
				(payload, context) -> sort(context.player(), payload.playerInventory()));
	}

	/** Sorts one section of the player's open menu. Never touches the cursor stack. */
	static void sort(ServerPlayer player, boolean playerInventory) {
		// Same rule vanilla applies to container clicks: spectators and dead players can't move items.
		if (player.isSpectator() || player.isDeadOrDying()) return;
		AbstractContainerMenu menu = player.containerMenu;
		if (!menu.stillValid(player)) return;
		List<Slot> slots = Sections.resolve(menu, player.getInventory(), playerInventory);
		if (slots.isEmpty()) return;
		List<ItemStack> sorted = Sorter.sorted(slots.stream().map(Slot::getItem).toList());
		for (int i = 0; i < slots.size(); i++) slots.get(i).set(sorted.get(i));
		menu.broadcastChanges();
	}
}
