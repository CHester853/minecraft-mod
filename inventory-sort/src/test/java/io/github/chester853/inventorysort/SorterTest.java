package io.github.chester853.inventorysort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class SorterTest {
	@BeforeAll
	static void boot() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		// Item components are bound on world load since 1.21.2; tests have no world, so bind them here.
		BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createWorldLookup())
				.forEach(DataComponentInitializers.PendingComponents::apply);
	}

	private static Map<Item, Integer> totals(List<ItemStack> stacks) {
		Map<Item, Integer> m = new HashMap<>();
		for (ItemStack s : stacks) if (!s.isEmpty()) m.merge(s.getItem(), s.getCount(), Integer::sum);
		return m;
	}

	@Test
	void mergesPartialStacks() {
		List<ItemStack> out = Sorter.sorted(List.of(new ItemStack(Items.DIRT, 32), new ItemStack(Items.DIRT, 40)));
		assertEquals(Items.DIRT, out.get(0).getItem());
		assertEquals(64, out.get(0).getCount());
		assertEquals(Items.DIRT, out.get(1).getItem());
		assertEquals(8, out.get(1).getCount());
	}

	@Test
	void fullSectionKeepsCounts() {
		List<ItemStack> in = new ArrayList<>();
		for (int i = 0; i < 27; i++) in.add(i % 2 == 0 ? new ItemStack(Items.DIRT, 33) : new ItemStack(Items.COBBLESTONE, 17));
		Map<Item, Integer> before = totals(in);
		List<ItemStack> out = Sorter.sorted(in);
		assertEquals(27, out.size());
		assertEquals(before, totals(out));
	}

	@Test
	void differentComponentsDoNotMerge() {
		ItemStack named = new ItemStack(Items.DIRT, 10);
		named.set(DataComponents.CUSTOM_NAME, Component.literal("x"));
		List<ItemStack> out = Sorter.sorted(List.of(new ItemStack(Items.DIRT, 10), named));
		assertEquals(10, out.get(0).getCount());
		assertEquals(10, out.get(1).getCount());
		assertTrue(out.get(0).has(DataComponents.CUSTOM_NAME) != out.get(1).has(DataComponents.CUSTOM_NAME));
	}

	@Test
	void groupsByCategory() {
		List<ItemStack> out = Sorter.sorted(List.of(
				new ItemStack(Items.APPLE, 1), new ItemStack(Items.DIAMOND_SWORD, 1), new ItemStack(Items.STONE, 1)));
		assertEquals(List.of(Items.STONE, Items.DIAMOND_SWORD, Items.APPLE),
				out.stream().map(ItemStack::getItem).toList());
	}

	@Test
	void padsWithEmpty() {
		List<ItemStack> out = Sorter.sorted(List.of(ItemStack.EMPTY, new ItemStack(Items.DIRT, 5), ItemStack.EMPTY));
		assertEquals(3, out.size());
		assertEquals(5, out.get(0).getCount());
		assertTrue(out.get(1).isEmpty());
		assertTrue(out.get(2).isEmpty());
	}

	@Test
	void doesNotMutateInput() {
		ItemStack a = new ItemStack(Items.DIRT, 32);
		ItemStack b = new ItemStack(Items.DIRT, 40);
		Sorter.sorted(List.of(a, b));
		assertEquals(32, a.getCount());
		assertEquals(40, b.getCount());
	}
}
