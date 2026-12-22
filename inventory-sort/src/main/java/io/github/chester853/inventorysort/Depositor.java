package io.github.chester853.inventorysort;

import java.util.List;

import net.minecraft.world.item.ItemStack;

/** Quick deposit: moves inventory stacks that could stack with something in the container. */
public final class Depositor {
	private Depositor() {}

	/** Mutates both lists in place: partial matching stacks fill first, then empty slots; leftovers stay. */
	public static void deposit(List<ItemStack> inventory, List<ItemStack> container) {
		for (int i = 0; i < inventory.size(); i++) {
			ItemStack src = inventory.get(i);
			if (src.isEmpty() || container.stream().noneMatch(c -> ItemStack.isSameItemSameComponents(c, src))) continue;
			for (ItemStack c : container) {
				if (src.isEmpty()) break;
				if (!ItemStack.isSameItemSameComponents(c, src)) continue;
				int move = Math.min(c.getMaxStackSize() - c.getCount(), src.getCount());
				if (move <= 0) continue;
				c.grow(move);
				src.shrink(move);
			}
			for (int j = 0; j < container.size() && !src.isEmpty(); j++) {
				if (!container.get(j).isEmpty()) continue;
				container.set(j, src.copy());
				src.setCount(0);
			}
			if (src.isEmpty()) inventory.set(i, ItemStack.EMPTY);
		}
	}
}
