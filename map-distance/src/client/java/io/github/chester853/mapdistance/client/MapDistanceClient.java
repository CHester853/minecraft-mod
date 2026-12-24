package io.github.chester853.mapdistance.client;

import io.github.chester853.mapdistance.MapDistanceMod;
import io.github.chester853.mapdistance.Target;
import io.github.chester853.mapdistance.TargetPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;

/** Draws "Treasure: 342 blocks" above the hotbar from the server's last {@link TargetPayload}. */
public class MapDistanceClient implements ClientModInitializer {
	private static final int WHITE = 0xFFFFFFFF;

	private static TargetPayload last = TargetPayload.NONE;

	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(TargetPayload.TYPE, (payload, context) -> last = payload);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> last = TargetPayload.NONE);
		HudElementRegistry.attachElementAfter(VanillaHudElements.HELD_ITEM_TOOLTIP,
				Identifier.fromNamespaceAndPath(MapDistanceMod.MOD_ID, "line"),
				MapDistanceClient::drawLine);
	}

	private static void drawLine(GuiGraphicsExtractor graphics) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.gameMode == null || last.label().isEmpty()) return;
		// Hide at once when the map leaves the hand, without waiting for the server's next payload.
		if (!player.getMainHandItem().has(DataComponents.MAP_ID) && !player.getOffhandItem().has(DataComponents.MAP_ID)) return;
		Font font = mc.font;
		String text = new Target(last.label(), last.x(), last.z()).text(player.getX(), player.getZ());
		// Vanilla draws the held-item name at guiHeight - 59 (14 lower when the player can't be hurt); sit one line above it.
		int y = graphics.guiHeight() - 59 - (font.lineHeight + 3);
		if (!mc.gameMode.canHurtPlayer()) y += 14;
		graphics.text(font, text, (graphics.guiWidth() - font.width(text)) / 2, y, WHITE, true);
	}
}
