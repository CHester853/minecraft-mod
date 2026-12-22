package io.github.chester853.inventorysort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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

class DepositorTest {
	@BeforeAll
	static void boot() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		// Item components are bound on world load since 1.21.2; tests have no world, so bind them here.
		BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createWorldLookup())
				.forEach(DataComponentInitializers.PendingComponents::apply);
	}

	private static ItemStack s(Item item, int n) {
		return new ItemStack(item, n);
	}

	private static List<ItemStack> list(ItemStack... stacks) {
		return new ArrayList<>(Arrays.asList(stacks));
	}

	private static void assertStack(Item item, int count, ItemStack actual) {
		assertEquals(item, actual.getItem());
		assertEquals(count, actual.getCount());
	}

	@Test
	void topsUpThenEmptySlots() {
		List<ItemStack> box = list(s(Items.STONE, 20), ItemStack.EMPTY);
		List<ItemStack> inv = list(s(Items.STONE, 64));
		Depositor.deposit(inv, box);
		assertStack(Items.STONE, 64, box.get(0));
		assertStack(Items.STONE, 20, box.get(1));
		assertTrue(inv.get(0).isEmpty());
	}

	@Test
	void noMatchStays() {
		List<ItemStack> box = list(s(Items.DIRT, 1), ItemStack.EMPTY);
		List<ItemStack> inv = list(s(Items.STONE, 10));
		Depositor.deposit(inv, box);
		assertStack(Items.STONE, 10, inv.get(0));
		assertStack(Items.DIRT, 1, box.get(0));
		assertTrue(box.get(1).isEmpty());
	}

	@Test
	void renamedDoesNotMatchPlain() {
		ItemStack fancy = s(Items.STONE, 5);
		fancy.set(DataComponents.CUSTOM_NAME, Component.literal("Fancy"));
		List<ItemStack> box = list(s(Items.STONE, 1), ItemStack.EMPTY);
		List<ItemStack> inv = list(fancy);
		Depositor.deposit(inv, box);
		assertStack(Items.STONE, 5, inv.get(0));
		assertStack(Items.STONE, 1, box.get(0));
		assertTrue(box.get(1).isEmpty());
	}

	@Test
	void fullContainerKeepsRemainder() {
		List<ItemStack> box = list(s(Items.STONE, 60));
		List<ItemStack> inv = list(s(Items.STONE, 10));
		Depositor.deposit(inv, box);
		assertStack(Items.STONE, 64, box.get(0));
		assertStack(Items.STONE, 6, inv.get(0));
	}

	@Test
	void skipsFullStacksAndUsesEmptySlot() {
		List<ItemStack> box = list(s(Items.STONE, 64), ItemStack.EMPTY);
		List<ItemStack> inv = list(s(Items.STONE, 5));
		Depositor.deposit(inv, box);
		assertStack(Items.STONE, 64, box.get(0));
		assertStack(Items.STONE, 5, box.get(1));
		assertTrue(inv.get(0).isEmpty());
	}

	@Test
	void multipleSourceStacks() {
		List<ItemStack> box = list(s(Items.STONE, 60), ItemStack.EMPTY, ItemStack.EMPTY);
		List<ItemStack> inv = list(s(Items.STONE, 10), s(Items.STONE, 10));
		Depositor.deposit(inv, box);
		assertStack(Items.STONE, 64, box.get(0));
		assertStack(Items.STONE, 16, box.get(1));
		assertTrue(box.get(2).isEmpty());
		assertTrue(inv.get(0).isEmpty());
		assertTrue(inv.get(1).isEmpty());
	}

	@Test
	void unstackableMatchGoesToEmptySlot() {
		List<ItemStack> box = list(s(Items.IRON_PICKAXE, 1), ItemStack.EMPTY);
		List<ItemStack> inv = list(s(Items.IRON_PICKAXE, 1));
		Depositor.deposit(inv, box);
		assertStack(Items.IRON_PICKAXE, 1, box.get(1));
		assertTrue(inv.get(0).isEmpty());
	}
}
