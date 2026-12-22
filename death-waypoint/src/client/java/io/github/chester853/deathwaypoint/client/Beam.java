package io.github.chester853.deathwaypoint.client;

import java.util.List;
import java.util.Optional;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.chester853.deathwaypoint.Guide;
import io.github.chester853.deathwaypoint.WaypointPayload;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.phys.Vec3;

/** Draws the beam over the target and, when close, a label above it. Both show through terrain. */
final class Beam {
	private static final int FULL_BRIGHT = 0xF000F0;
	private static final int BEAM_RED = 0xCCFF6B6B, BEAM_PURPLE = 0xCCC58CFF, LABEL_BACKGROUND = 0x99000000;
	private static final double LABEL_RANGE = 32;
	/** Past this, the beam is drawn closer along the same direction so the far plane never clips it. */
	private static final double MAX_DRAW = 96;

	private Beam() {
	}

	static void register() {
		LevelRenderEvents.COLLECT_SUBMITS.register(Beam::submit);
	}

	private static void submit(LevelSubmitContext context) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		WaypointPayload p = DeathWaypointClient.current();
		if (p == null || player == null || mc.level == null || p.state() != WaypointPayload.ACTIVE) return;

		BlockPos target;
		boolean portal = false;
		if (p.dimension() == player.level().dimension()) {
			target = p.pos();
		} else {
			Optional<BlockPos> spot = Guide.portalSpot(p.dimension(), p.pos(), player.level().dimension());
			if (spot.isEmpty()) return;
			target = spot.get();
			portal = true;
		}

		CameraRenderState camera = context.levelState().cameraRenderState;
		Vec3 cam = camera.pos;
		double dx = target.getX() + 0.5 - cam.x, dz = target.getZ() + 0.5 - cam.z;
		double dist = Math.hypot(dx, dz);
		double scale = dist > MAX_DRAW ? MAX_DRAW / dist : 1;
		double drawDist = dist * scale;
		float width = (float) Math.max(0.15, drawDist * 0.004);
		float bottom = (float) (target.getY() - cam.y), top = (float) (mc.level.getMaxY() - cam.y);
		// A pulled-in beam stands in for a far one, so start it below the camera instead of at the real block.
		if (scale < 1) bottom = -64;

		PoseStack pose = context.poseStack();
		pose.pushPose();
		pose.translate(dx * scale, 0, dz * scale);
		// Four quads round the axis so it reads as a beam from every side, whatever face culling does.
		for (int i = 0; i < 4; i++) {
			pose.pushPose();
			pose.rotate(Axis.YP.rotationDegrees(90 * i));
			pose.translate(0, 0, width / 2);
			context.submitNodeCollector().submitTextBackground(pose, -width / 2, bottom, width / 2, top,
					portal ? BEAM_PURPLE : BEAM_RED, Font.DisplayMode.SEE_THROUGH, FULL_BRIGHT);
			pose.popPose();
		}
		pose.popPose();

		if (dist <= LABEL_RANGE) label(context, camera, dx, target.getY() + 1.5 - cam.y, dz, labelText(p, portal));
	}

	private static Component labelText(WaypointPayload p, boolean portal) {
		MutableComponent text = Component.literal("☠ ").withColor(DeathWaypointClient.WHITE);
		if (portal) return text.append(Component.literal(Guide.dimensionName(p.dimension()) + " portal here")
				.withColor(DeathWaypointClient.PURPLE));
		List<DeathWaypointClient.Part> timer = DeathWaypointClient.timer(p);
		for (DeathWaypointClient.Part part : timer) text.append(Component.literal(part.text()).withColor(part.colour()));
		return text;
	}

	/** Same placement and scale as a vanilla name tag. */
	private static void label(LevelSubmitContext context, CameraRenderState camera, double x, double y, double z,
			Component text) {
		Font font = Minecraft.getInstance().font;
		PoseStack pose = context.poseStack();
		pose.pushPose();
		pose.translate(x, y, z);
		pose.rotate(camera.orientation);
		pose.scale(0.025F, -0.025F, 0.025F);
		context.submitNodeCollector().submitText(pose, -font.width(text) / 2f, 0, text.getVisualOrderText(), false,
				Font.DisplayMode.SEE_THROUGH, FULL_BRIGHT, DeathWaypointClient.WHITE, LABEL_BACKGROUND, 0);
		pose.popPose();
	}
}
