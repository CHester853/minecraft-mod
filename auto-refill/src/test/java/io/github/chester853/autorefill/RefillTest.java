package io.github.chester853.autorefill;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class RefillTest {
	@BeforeAll
	static void boot() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		// Item components are bound on world load since 1.21.2; tests have no world, so bind them here.
		BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createWorldLookup())
				.forEach(DataComponentInitializers.PendingComponents::apply);
	}

	/** 41 empty slots with {@code stacks} placed from slot 9 on. */
	private static List<ItemStack> inv(ItemStack... stacks) {
		List<ItemStack> slots = new ArrayList<>();
		for (int i = 0; i < 41; i++) slots.add(ItemStack.EMPTY);
		for (int i = 0; i < stacks.length; i++) slots.set(9 + i, stacks[i]);
		return slots;
	}

	private static ItemStack s(net.minecraft.world.item.Item item) {
		return new ItemStack(item);
	}

	@Test
	void sameTierFirst() {
		assertEquals(10, Refill.pick(inv(s(Items.DIAMOND_PICKAXE), s(Items.STONE_PICKAXE), s(Items.WOODEN_PICKAXE)),
				s(Items.STONE_PICKAXE)));
	}

	@Test
	void closestLowerTierNext() {
		assertEquals(10, Refill.pick(inv(s(Items.WOODEN_PICKAXE), s(Items.STONE_PICKAXE), s(Items.NETHERITE_PICKAXE)),
				s(Items.IRON_PICKAXE)));
	}

	@Test
	void closestHigherTierLast() {
		assertEquals(10, Refill.pick(inv(s(Items.NETHERITE_PICKAXE), s(Items.DIAMOND_PICKAXE), s(Items.STONE_AXE)),
				s(Items.STONE_PICKAXE)));
	}

	@Test
	void otherToolKindsNeverMatch() {
		assertEquals(-1, Refill.pick(inv(s(Items.STONE_AXE), s(Items.STONE_SHOVEL), s(Items.STONE_SWORD)),
				s(Items.STONE_PICKAXE)));
	}

	@Test
	void untieredToolNeedsSameItem() {
		assertEquals(10, Refill.pick(inv(s(Items.FISHING_ROD), s(Items.SHEARS)), s(Items.SHEARS)));
		assertEquals(-1, Refill.pick(inv(s(Items.CARROT_ON_A_STICK)), s(Items.WARPED_FUNGUS_ON_A_STICK)));
	}

	@Test
	void stacksNeedExactMatch() {
		assertEquals(-1, Refill.pick(inv(s(Items.SPRUCE_PLANKS)), s(Items.OAK_PLANKS)));
		assertEquals(-1, Refill.pick(inv(PotionContents.createItemStack(Items.POTION, Potions.SWIFTNESS)),
				PotionContents.createItemStack(Items.POTION, Potions.HEALING)));
	}

	@Test
	void customNamesAreIgnored() {
		ItemStack named = new ItemStack(Items.TORCH, 5);
		named.set(DataComponents.CUSTOM_NAME, Component.literal("Cave Torches"));
		assertEquals(10, Refill.pick(inv(s(Items.OAK_PLANKS), named), s(Items.TORCH)));
		assertEquals(9, Refill.pick(inv(s(Items.TORCH)), named));
		ItemStack namedBread = s(Items.BREAD);
		namedBread.set(DataComponents.CUSTOM_NAME, Component.literal("Lunch"));
		assertEquals(10, Refill.pick(inv(s(Items.DRIED_KELP), s(Items.BREAD)), namedBread));
	}

	@Test
	void sameFoodBeforeOtherFood() {
		assertEquals(10, Refill.pick(inv(s(Items.DRIED_KELP), s(Items.BREAD)), s(Items.BREAD)));
	}

	@Test
	void leastFillingSafeFoodNext() {
		assertEquals(11, Refill.pick(inv(s(Items.COOKED_BEEF), s(Items.ROTTEN_FLESH), s(Items.BREAD),
				s(Items.GOLDEN_APPLE), s(Items.SPIDER_EYE)), s(Items.COOKED_PORKCHOP)));
		assertEquals(-1, Refill.pick(inv(s(Items.ROTTEN_FLESH), s(Items.PUFFERFISH)), s(Items.BREAD)));
	}

	@Test
	void sameFoodSmallestStackFirst() {
		assertEquals(10, Refill.pick(inv(new ItemStack(Items.BREAD, 20), new ItemStack(Items.BREAD, 3),
				s(Items.DRIED_KELP)), s(Items.BREAD)));
	}

	@Test
	void otherFoodSmallestStackBeforeLeastFilling() {
		assertEquals(10, Refill.pick(inv(new ItemStack(Items.DRIED_KELP, 40), new ItemStack(Items.COOKED_BEEF, 3)),
				s(Items.BREAD)));
	}

	@Test
	void nonFoodNeverFallsBackToFood() {
		assertEquals(-1, Refill.pick(inv(s(Items.BREAD)), s(Items.TORCH)));
	}

	@Test
	void neverTakesFromHotbar() {
		List<ItemStack> slots = inv(s(Items.TORCH));
		slots.set(2, s(Items.TORCH));
		assertEquals(9, Refill.pick(slots, s(Items.TORCH)));
		slots.set(9, ItemStack.EMPTY);
		assertEquals(-1, Refill.pick(slots, s(Items.TORCH)));
	}
}
