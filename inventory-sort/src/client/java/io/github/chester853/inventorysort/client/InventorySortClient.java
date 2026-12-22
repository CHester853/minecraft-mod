package io.github.chester853.inventorysort.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.chester853.inventorysort.DepositPayload;
import io.github.chester853.inventorysort.InventorySortMod;
import io.github.chester853.inventorysort.Sections;
import io.github.chester853.inventorysort.SortPayload;
import io.github.chester853.inventorysort.client.mixin.ContainerScreenAccessor;
import io.github.chester853.inventorysort.client.mixin.RecipeBookScreenAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;

public class InventorySortClient implements ClientModInitializer {
	private static final int SIZE = 11;
	/** Main inventory grid top edge in the survival inventory screen (vanilla layout). */
	private static final int INVENTORY_GRID_Y = 84;
	private static final WidgetSprites SPRITES = new WidgetSprites(
			Identifier.fromNamespaceAndPath(InventorySortMod.MOD_ID, "sort"),
			Identifier.fromNamespaceAndPath(InventorySortMod.MOD_ID, "sort_highlighted"));
	private static final WidgetSprites DEPOSIT_SPRITES = new WidgetSprites(
			Identifier.fromNamespaceAndPath(InventorySortMod.MOD_ID, "deposit"),
			Identifier.fromNamespaceAndPath(InventorySortMod.MOD_ID, "deposit_highlighted"));

	private static KeyMapping sortKey;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(InventorySortMod.MOD_ID, "main"));
		sortKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.inventory-sort.sort", InputConstants.Type.KEYBOARD, InputConstants.KEY_R, category));

		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (!(screen instanceof AbstractContainerScreen<?> s)) return;
			// Server without the mod would drop the packet: hide the feature instead of a dead button.
			if (!ClientPlayNetworking.canSend(SortPayload.TYPE) || client.player.isSpectator()) return;
			boolean storage = isStorage(s);
			if (!storage && !(screen instanceof InventoryScreen)) return;
			ContainerScreenAccessor a = (ContainerScreenAccessor) s;

			ImageButton playerButton = button(true);
			Screens.getWidgets(screen).add(playerButton);
			ImageButton containerButton = storage ? button(false) : null;
			if (containerButton != null) Screens.getWidgets(screen).add(containerButton);
			ImageButton depositButton = storage && ClientPlayNetworking.canSend(DepositPayload.TYPE) ? depositButton() : null;
			if (depositButton != null) Screens.getWidgets(screen).add(depositButton);

			// Re-place every frame: the recipe book moves the survival inventory sideways.
			ScreenEvents.beforeExtract(screen).register((scr, graphics) -> {
				int x = a.inventorySort$leftPos() + a.inventorySort$imageWidth() - 7 - SIZE;
				int top = a.inventorySort$topPos();
				playerButton.setX(x);
				playerButton.setY(storage ? top + a.inventorySort$inventoryLabelY() - 2 : top + INVENTORY_GRID_Y - SIZE - 1);
				if (containerButton != null) {
					containerButton.setX(x);
					containerButton.setY(top + a.inventorySort$titleLabelY() - 2);
				}
				if (depositButton != null) {
					depositButton.setX(x - SIZE - 2);
					depositButton.setY(playerButton.getY());
				}
			});

			ScreenKeyboardEvents.afterKeyPress(screen).register((scr, key) -> {
				if (!sortKey.matches(key) || isTyping(scr) || recipeBookOpen(scr)) return;
				SlotWidget hovered = a.inventorySort$hoveredSlot();
				if (hovered == null) return;
				Slot slot = hovered.slot();
				var playerInv = Minecraft.getInstance().player.getInventory();
				if (slot.container == playerInv) {
					if (Sections.isMainInventoryIndex(slot.getContainerSlot())) ClientPlayNetworking.send(new SortPayload(true));
				} else if (storage) {
					ClientPlayNetworking.send(new SortPayload(false));
				}
			});
		});
	}

	private static ImageButton button(boolean playerInventory) {
		ImageButton b = new ImageButton(0, 0, SIZE, SIZE, SPRITES,
				btn -> ClientPlayNetworking.send(new SortPayload(playerInventory)),
				Component.translatable("button.inventory-sort.sort"));
		b.setTooltip(Tooltip.create(Component.translatable("button.inventory-sort.sort")));
		return b;
	}

	private static ImageButton depositButton() {
		ImageButton b = new ImageButton(0, 0, SIZE, SIZE, DEPOSIT_SPRITES,
				btn -> ClientPlayNetworking.send(new DepositPayload()),
				Component.translatable("button.inventory-sort.deposit"));
		b.setTooltip(Tooltip.create(Component.translatable("button.inventory-sort.deposit")));
		return b;
	}

	private static boolean isStorage(AbstractContainerScreen<?> s) {
		return s.getMenu() instanceof ChestMenu || s.getMenu() instanceof ShulkerBoxMenu;
	}

	/** Vanilla 26.4 also binds R to "repeat last recipe" while the recipe book is open; let it win there. */
	private static boolean recipeBookOpen(Screen screen) {
		return screen instanceof RecipeBookScreenAccessor r && r.inventorySort$recipeBook().isActive();
	}

	/** True when a text box (e.g. recipe-book search) has focus, so R types a letter instead. */
	private static boolean isTyping(GuiEventListener l) {
		while (l instanceof ContainerEventHandler c) {
			GuiEventListener f = c.getFocused();
			if (f instanceof EditBox e) return e.isFocused();
			l = f;
		}
		return false;
	}
}
