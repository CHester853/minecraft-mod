package io.github.chester853.inventorysort;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

/** Merges and orders a section's stacks. Pure: never mutates its input. */
public final class Sorter {
	private Sorter() {}

	private static final Comparator<ItemStack> ORDER = Comparator
			.comparingInt(Sorter::category)
			.thenComparingInt(s -> BuiltInRegistries.ITEM.getId(s.getItem()))
			.thenComparing(Comparator.comparingInt(ItemStack::getCount).reversed());

	/** Same size as {@code stacks}: merged, sorted stacks first, then {@link ItemStack#EMPTY}. */
	public static List<ItemStack> sorted(List<ItemStack> stacks) {
		List<ItemStack> merged = new ArrayList<>();
		for (ItemStack in : stacks) {
			if (in.isEmpty()) continue;
			ItemStack rest = in.copy();
			for (ItemStack m : merged) {
				if (rest.isEmpty()) break;
				if (!ItemStack.isSameItemSameComponents(m, rest)) continue;
				int move = Math.min(rest.getCount(), m.getMaxStackSize() - m.getCount());
				m.grow(move);
				rest.shrink(move);
			}
			if (!rest.isEmpty()) merged.add(rest);
		}
		merged.sort(ORDER); // List.sort is stable, so equal keys keep their original order
		while (merged.size() < stacks.size()) merged.add(ItemStack.EMPTY);
		return merged;
	}

	/** 0 block, 1 tool/weapon/armor, 2 food, 3 everything else. */
	static int category(ItemStack s) {
		if (s.getItem() instanceof BlockItem) return 0;
		if (s.has(DataComponents.TOOL) || s.has(DataComponents.WEAPON) || s.has(DataComponents.EQUIPPABLE)
				|| s.isDamageableItem()) return 1;
		if (s.has(DataComponents.FOOD)) return 2;
		return 3;
	}
}
