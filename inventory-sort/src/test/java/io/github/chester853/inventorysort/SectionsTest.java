package io.github.chester853.inventorysort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.Slot;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class SectionsTest {
	private static Inventory inv;

	@BeforeAll
	static void boot() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		inv = new Inventory(null, new EntityEquipment());
	}

	@Test
	void mainIndexRange() {
		for (int i : new int[] {0, 8, 36, 40}) assertFalse(Sections.isMainInventoryIndex(i), "index " + i);
		for (int i : new int[] {9, 35}) assertTrue(Sections.isMainInventoryIndex(i), "index " + i);
	}

	@Test
	void rejectsNonStorageMenu() {
		CraftingMenu crafting = new CraftingMenu(0, inv);
		assertTrue(Sections.resolve(crafting, inv, false).isEmpty());
		assertTrue(Sections.resolve(crafting, inv, true).isEmpty());
	}

	@Test
	void chestSectionsSplitAndSkipHotbar() {
		ChestMenu chest = ChestMenu.threeRows(0, inv);
		List<Slot> container = Sections.resolve(chest, inv, false);
		List<Slot> player = Sections.resolve(chest, inv, true);
		assertEquals(27, container.size());
		assertTrue(container.stream().noneMatch(s -> s.container == inv));
		assertEquals(27, player.size());
		assertTrue(player.stream().allMatch(s -> s.container == inv && s.getContainerSlot() >= 9 && s.getContainerSlot() <= 35));
	}
}
