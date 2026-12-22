package io.github.chester853.deathwaypoint.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import io.github.chester853.deathwaypoint.DeathWaypointMod;
import io.github.chester853.deathwaypoint.Guide;
import io.github.chester853.deathwaypoint.WaypointPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

/** Draws the one-line HUD under the crosshair from the server's last {@link WaypointPayload}. */
public class DeathWaypointClient implements ClientModInitializer {
	static final int AMBER = 0xFFFFD84A, RED = 0xFFFF6B6B, GREY = 0xFF9A9AA3, PURPLE = 0xFFC58CFF, WHITE = 0xFFE8E8E8;
	private static final int BACKGROUND = 0x99000000;
	/** How long the recovered / lost message stays (3 s). */
	private static final int END_TICKS = 60;
	private static final int LOW_TICKS = 1200;

	/** One coloured run of text. */
	record Part(String text, int colour) {
	}

	private static WaypointPayload last = WaypointPayload.EMPTY;
	private static long receivedAt;

	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(WaypointPayload.TYPE, (payload, context) -> {
			// The server sends the end state once, then "none"; keep the end message on screen for its 3 s.
			if (payload.state() == WaypointPayload.NONE && ended() && gameTime() - receivedAt < END_TICKS) return;
			last = payload;
			receivedAt = gameTime();
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> last = WaypointPayload.EMPTY);

		HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR,
				Identifier.fromNamespaceAndPath(DeathWaypointMod.MOD_ID, "line"),
				DeathWaypointClient::drawLine);
		Beam.register();
	}

	/** The payload to show now, or null when nothing should be shown. */
	static WaypointPayload current() {
		if (last.state() == WaypointPayload.NONE) return null;
		if (ended() && gameTime() - receivedAt >= END_TICKS) return null;
		return last;
	}

	private static boolean ended() {
		return last.state() == WaypointPayload.RECOVERED || last.state() == WaypointPayload.LOST;
	}

	static long gameTime() {
		Minecraft mc = Minecraft.getInstance();
		return mc.level == null ? 0 : mc.level.getGameTime();
	}

	/** The timer part: counts down locally between the server's once-a-second updates unless paused. */
	static List<Part> timer(WaypointPayload p) {
		List<Part> parts = new ArrayList<>();
		if (p.ticksLeft() < 0) return parts;
		if (p.paused()) {
			parts.add(new Part("⏸ " + Guide.clock(p.ticksLeft()), GREY));
			return parts;
		}
		int left = (int) Math.max(0, p.ticksLeft() - (gameTime() - receivedAt));
		boolean low = left < LOW_TICKS;
		parts.add(new Part(Guide.clock(left), low ? RED : AMBER));
		if (low && gameTime() % 20 < 10) parts.add(new Part(" ●", RED));
		return parts;
	}

	static List<Part> lineParts(WaypointPayload p, LocalPlayer player) {
		List<Part> parts = new ArrayList<>();
		if (p.state() == WaypointPayload.RECOVERED) return List.of(new Part("✔ Items recovered", WHITE));
		if (p.state() == WaypointPayload.LOST) return List.of(new Part("✖ Items lost", RED));

		parts.add(new Part("☠ ", WHITE));
		BlockPos target = null;
		if (p.dimension() == player.level().dimension()) {
			target = p.pos();
		} else {
			Optional<BlockPos> spot = Guide.portalSpot(p.dimension(), p.pos(), player.level().dimension());
			parts.add(new Part(Guide.dimensionName(p.dimension()), PURPLE));
			if (spot.isPresent()) {
				target = spot.get();
				parts.add(new Part(" · portal spot ", WHITE));
			} else {
				parts.add(new Part(" " + p.pos().getX() + ", " + p.pos().getZ(), WHITE));
			}
		}
		if (target != null) {
			double tx = target.getX() + 0.5, tz = target.getZ() + 0.5;
			parts.add(new Part(Guide.distance(player.getX(), player.getZ(), tx, tz), RED));
			parts.add(new Part(" " + Guide.arrow(player.getX(), player.getZ(), player.getYRot(), tx, tz), WHITE));
		}
		List<Part> timer = timer(p);
		if (!timer.isEmpty()) {
			parts.add(new Part(" · ", WHITE));
			parts.addAll(timer);
		}
		return parts;
	}

	private static void drawLine(GuiGraphicsExtractor graphics) {
		Minecraft mc = Minecraft.getInstance();
		WaypointPayload p = current();
		if (p == null || mc.player == null) return;
		Font font = mc.font;
		List<Part> parts = lineParts(p, mc.player);
		int width = 0;
		for (Part part : parts) width += font.width(part.text());
		int x = (graphics.guiWidth() - width) / 2, y = graphics.guiHeight() / 2 + 12;
		graphics.fill(x - 3, y - 1, x + width + 3, y + font.lineHeight, BACKGROUND);
		for (Part part : parts) {
			graphics.text(font, part.text(), x, y, part.colour(), false);
			x += font.width(part.text());
		}
	}
}
