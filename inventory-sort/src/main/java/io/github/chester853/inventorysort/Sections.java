package io.github.chester853.inventorysort;

import java.util.List;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;

/** Which slots of an open menu make up a sortable section. Empty list = nothing to sort. */
public final class Sections {
	private Sections() {}

	public static List<Slot> resolve(AbstractContainerMenu menu, Inventory playerInv, boolean playerInventory) {
		boolean storage = menu instanceof ChestMenu || menu instanceof ShulkerBoxMenu;
		if (playerInventory) {
			if (!storage && !(menu instanceof InventoryMenu)) return List.of();
			return menu.slots.stream()
					.filter(s -> s.container == playerInv && isMainInventoryIndex(s.getContainerSlot()))
					.toList();
		}
		if (!storage) return List.of();
		return menu.slots.stream().filter(s -> s.container != playerInv).toList();
	}

	/** Player inventory slots 9..35; 0..8 is the hotbar, 36+ armor and offhand. */
	public static boolean isMainInventoryIndex(int i) {
		return 9 <= i && i <= 35;
	}
}
