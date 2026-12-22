package io.github.chester853.treefelling.client;

import io.github.chester853.treefelling.ChargePayload;
import io.github.chester853.treefelling.TreeFellingMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** Draws the charge ring around the crosshair from the server's last {@link ChargePayload}. */
public class TreeFellingClient implements ClientModInitializer {
	private static final int ARMED = 600, TAPS = 5, INNER = 8, OUTER = 10;
	private static final int WHITE = 0xFFFFFFFF, GREEN = 0xFF4CD137, YELLOW = 0xFFF5D020, RED = 0xFFFF3B30;
	private static final int TRACK = 0x59000000;
	/** Flash length in ticks (0.4 s) after the ring arms or re-arms. */
	private static final int FLASH = 8;

	private static ChargePayload last = new ChargePayload(0, 0);
	private static long receivedAt;
	private static long flashAt = -FLASH;
	private static float partialTick;

	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(ChargePayload.TYPE, (payload, context) -> {
			last = payload;
			receivedAt = gameTime();
			// A full window is only ever sent on the tick the fifth tap arms it.
			if (payload.armedTicksLeft() == ARMED) flashAt = receivedAt;
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> last = new ChargePayload(0, 0));

		HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR,
				Identifier.fromNamespaceAndPath(TreeFellingMod.MOD_ID, "ring"), new HudElement() {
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

	private static long gameTime() {
		Minecraft mc = Minecraft.getInstance();
		return mc.level == null ? 0 : mc.level.getGameTime();
	}

	private static void drawRing(GuiGraphicsExtractor graphics) {
		float fill;
		int colour;
		if (last.armedTicksLeft() > 0) {
			float left = Math.max(0, last.armedTicksLeft() - (gameTime() - receivedAt) - partialTick) / ARMED;
			float seconds = left * ARMED / 20f;
			fill = left;
			colour = seconds > 15 ? GREEN : seconds > 5 ? YELLOW : RED;
		} else {
			// One tap is often just a sneak, so the ring waits for the second.
			fill = last.taps() < 2 ? 0 : (float) last.taps() / TAPS;
			colour = WHITE;
		}
		if (fill <= 0) return;

		boolean flash = gameTime() - flashAt + partialTick < FLASH;
		int inner = flash ? INNER - 1 : INNER, outer = flash ? OUTER + 1 : OUTER;
		int cx = graphics.guiWidth() / 2, cy = graphics.guiHeight() / 2;
		for (int dy = -outer; dy < outer; dy++) for (int dx = -outer; dx < outer; dx++) {
			double x = dx + 0.5, y = dy + 0.5, d = Math.sqrt(x * x + y * y);
			if (d < inner || d >= outer) continue;
			if (flash) {
				graphics.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, WHITE);
				continue;
			}
			// Clockwise from 12 o'clock, 0..1.
			double a = (Math.atan2(x, -y) / (2 * Math.PI) + 1) % 1;
			graphics.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, a < fill ? colour : TRACK);
		}
	}
}
