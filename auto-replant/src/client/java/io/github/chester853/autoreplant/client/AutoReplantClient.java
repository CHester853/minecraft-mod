package io.github.chester853.autoreplant.client;

import io.github.chester853.autoreplant.AutoReplantMod;
import io.github.chester853.autoreplant.ProtectPayload;
import io.github.chester853.autoreplant.client.mixin.ContainerScreenAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class AutoReplantClient implements ClientModInitializer {
	private static final int SIZE = 11;
	/** Main inventory grid top edge in the survival inventory screen (vanilla layout). */
	private static final int INVENTORY_GRID_Y = 84;
	/** Room for inventory-sort's button (11 px, 7 px from the edge) plus a 2 px gap. */
	private static final int RIGHT_OFFSET = 7 + SIZE + 2 + SIZE;

	/** Last value the server sent; the button only exists once the server has the mod. */
	private static boolean protectOn = true;

	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(ProtectPayload.TYPE, (payload, context) -> protectOn = payload.on());

		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (!(screen instanceof InventoryScreen inv)) return;
			// Server without the mod would drop the packet: hide the feature instead of a dead button.
			if (!ClientPlayNetworking.canSend(ProtectPayload.TYPE)) return;
			ContainerScreenAccessor a = (ContainerScreenAccessor) inv;

			// One button per state, so each keeps its own sprite and tooltip; only one is visible.
			ImageButton on = button("on");
			ImageButton off = button("off");
			Screens.getWidgets(screen).add(on);
			Screens.getWidgets(screen).add(off);

			// Re-place every frame: the recipe book moves the survival inventory sideways.
			ScreenEvents.beforeExtract(screen).register((scr, graphics) -> {
				int x = a.autoReplant$leftPos() + a.autoReplant$imageWidth() - RIGHT_OFFSET;
				int y = a.autoReplant$topPos() + INVENTORY_GRID_Y - SIZE - 1;
				for (ImageButton b : new ImageButton[] {on, off}) {
					b.setX(x);
					b.setY(y);
				}
				on.setVisible(protectOn);
				off.setVisible(!protectOn);
			});
		});
	}

	private static ImageButton button(String state) {
		WidgetSprites sprites = new WidgetSprites(
				Identifier.fromNamespaceAndPath(AutoReplantMod.MOD_ID, "protect_" + state),
				Identifier.fromNamespaceAndPath(AutoReplantMod.MOD_ID, "protect_" + state + "_highlighted"));
		Component label = Component.translatable("button.auto-replant." + state);
		ImageButton b = new ImageButton(0, 0, SIZE, SIZE, sprites,
				btn -> ClientPlayNetworking.send(new ProtectPayload(!protectOn)), label);
		b.setTooltip(Tooltip.create(label.copy().append("\n")
				.append(Component.translatable("button.auto-replant." + state + ".hint").withStyle(ChatFormatting.GRAY))));
		return b;
	}
}
