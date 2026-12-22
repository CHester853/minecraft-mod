package io.github.chester853.autorefill;

import java.util.List;
import java.util.Set;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Chooses which inventory stack replaces one that ran out. Pure: never mutates its input. */
public final class Refill {
	private Refill() {}

	private static final long NO = Long.MAX_VALUE;
	private static final Set<String> TOOL_KINDS = Set.of("sword", "pickaxe", "axe", "shovel", "hoe", "spear");
	/** Never picked as a stand-in for another food: harmful, or too precious to eat by accident. */
	private static final Set<Item> SKIP_FOOD = Set.of(Items.ROTTEN_FLESH, Items.SPIDER_EYE, Items.PUFFERFISH,
			Items.POISONOUS_POTATO, Items.CHICKEN, Items.SUSPICIOUS_STEW, Items.CHORUS_FRUIT,
			Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE);

	/**
	 * Index into {@code slots} (laid out like {@code Inventory}) of the best replacement for {@code gone},
	 * or -1. Searches only the main inventory (9..35), never the hotbar, so the hotbar layout stays put.
	 */
	public static int pick(List<ItemStack> slots, ItemStack gone) {
		int best = -1;
		long bestScore = NO;
		for (int i = 9; i < 36; i++) {
			long s = score(gone, slots.get(i));
			if (s < bestScore) {
				best = i;
				bestScore = s;
			}
		}
		return best;
	}

	/** Lower is better; {@link #NO} means not a replacement. */
	static long score(ItemStack gone, ItemStack c) {
		if (c.isEmpty()) return NO;
		if (gone.isDamageableItem()) {
			String kind = toolKind(gone);
			if (kind == null) return c.is(gone.getItem()) ? 0 : NO;
			if (!kind.equals(toolKind(c))) return NO;
			// Max durability ranks the tier: gold < wood < stone < copper < iron < diamond < netherite.
			int tier = gone.getMaxDamage(), ct = c.getMaxDamage();
			if (ct == tier) return 0;
			return ct < tier ? tier - ct : (1L << 32) + ct - tier; // closest lower first, then closest higher
		}
		boolean isFood = gone.has(DataComponents.FOOD);
		// Same food: smallest stack first (count <= 99, so always below any other food).
		if (ItemStack.isSameItemSameComponents(unnamed(gone), unnamed(c))) return isFood ? c.getCount() : 0;
		FoodProperties food = c.get(DataComponents.FOOD);
		if (!isFood || food == null || SKIP_FOOD.contains(c.getItem())) return NO;
		// Other food: smallest stack first, then least filling (nutrition <= 20, saturation * 10 < 1000).
		return 1_000 + c.getCount() * 1_000_000L + food.nutrition() * 1_000L + Math.round(food.saturation() * 10);
	}

	/** Anvil names don't count as a difference; everything else (potion type, enchantments, ...) does. */
	private static ItemStack unnamed(ItemStack s) {
		ItemStack copy = s.copy();
		copy.remove(DataComponents.CUSTOM_NAME);
		return copy;
	}

	/** "pickaxe" for any {@code *_pickaxe}, etc.; null for items with no tiers. */
	static String toolKind(ItemStack s) {
		String path = BuiltInRegistries.ITEM.getKey(s.getItem()).getPath();
		String kind = path.substring(path.lastIndexOf('_') + 1);
		return TOOL_KINDS.contains(kind) ? kind : null;
	}
}
