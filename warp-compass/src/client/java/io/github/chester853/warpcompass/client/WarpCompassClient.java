package io.github.chester853.warpcompass.client;

import io.github.chester853.warpcompass.Warp;
import io.github.chester853.warpcompass.WarpCompassMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;

/** Draws a ring around the crosshair that fills over the 5-second hold. */
public class WarpCompassClient implements ClientModInitializer {
	// Same ring size and track colour as tree-felling's charge ring.
	private static final int INNER = 8, OUTER = 10, WHITE = 0xFFFFFFFF, TRACK = 0x59000000;

	private static float partialTick;

	@Override
	public void onInitializeClient() {
		HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR,
				Identifier.fromNamespaceAndPath(WarpCompassMod.MOD_ID, "ring"), new HudElement() {
					@Override
					public void update(DeltaTracker delta) {
						partialTick = delta.getGameTimeDeltaPartialTick(false);
					}

					@Override
					public void extractRenderState(GuiGraphicsExtractor graphics) {
						drawRing(graphics);
					}
				});
	}

	private static void drawRing(GuiGraphicsExtractor graphics) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || !player.isUsingItem() || !player.getUseItem().is(WarpCompassMod.WARP_COMPASS)) return;
		float fill = Math.min(1f, player.getTicksUsingItem(partialTick) / Warp.HOLD_TICKS);
		int cx = graphics.guiWidth() / 2, cy = graphics.guiHeight() / 2;
		for (int dy = -OUTER; dy < OUTER; dy++) for (int dx = -OUTER; dx < OUTER; dx++) {
			double x = dx + 0.5, y = dy + 0.5, d = Math.sqrt(x * x + y * y);
			if (d < INNER || d >= OUTER) continue;
			// Clockwise from 12 o'clock, 0..1.
			double a = (Math.atan2(x, -y) / (2 * Math.PI) + 1) % 1;
			graphics.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, a < fill ? WHITE : TRACK);
		}
	}
}
