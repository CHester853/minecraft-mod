package io.github.chester853.warptotem.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import io.github.chester853.warptotem.WarpTotemBlockEntity;
import io.github.chester853.warptotem.WarpTotemMod;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/** Draws the floating, bobbing, spinning pearl above the pedestal. */
public class WarpTotemRenderer implements BlockEntityRenderer<WarpTotemBlockEntity, WarpTotemRenderer.State> {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(WarpTotemMod.MOD_ID, "textures/block/warp_totem_pearl.png");
	private static final float HALF = 0.25f; // 8 px cube
	private static final int FULL_BRIGHT = 0xF000F0;

	public static class State extends BlockEntityRenderState {
		float ticks;
	}

	public WarpTotemRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(WarpTotemBlockEntity be, State state, float partialTick, Vec3 camera,
			ModelFeatureRenderer.CrumblingOverlay crumbling) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTick, camera, crumbling);
		state.ticks = (be.getLevel() == null ? 0 : be.getLevel().getGameTime()) + partialTick;
	}

	/** The pearl floats 1.4-2.1 blocks up, outside the lower block's own bounds. */
	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		float bob = 0.1f * (float) Math.sin(state.ticks * (2 * Math.PI / 60)); // ~3 s period
		float spin = state.ticks * (360f / 160f); // 1 turn per 8 s
		poseStack.pushPose();
		poseStack.translate(0.5f, 1.5f + bob + HALF, 0.5f); // cube centre
		poseStack.rotateDegrees(Axis.YP, spin);
		RenderType type = RenderTypes.entityCutout(TEXTURE);
		collector.submitCustomGeometry(poseStack, type, (pose, vc) -> cube(pose, vc));
		poseStack.popPose();
	}

	private static void cube(PoseStack.Pose pose, VertexConsumer vc) {
		float h = HALF;
		quad(pose, vc, 0, 0, -1, -h, -h, -h, -h, h, -h, h, h, -h, h, -h, -h); // north
		quad(pose, vc, 0, 0, 1, h, -h, h, h, h, h, -h, h, h, -h, -h, h); // south
		quad(pose, vc, 1, 0, 0, h, -h, -h, h, h, -h, h, h, h, h, -h, h); // east
		quad(pose, vc, -1, 0, 0, -h, -h, h, -h, h, h, -h, h, -h, -h, -h, -h); // west
		quad(pose, vc, 0, 1, 0, -h, h, -h, -h, h, h, h, h, h, h, h, -h); // up
		quad(pose, vc, 0, -1, 0, -h, -h, h, -h, -h, -h, h, -h, -h, h, -h, h); // down
	}

	/** Four corners, wound so the front faces the given normal; uv spans the whole texture. */
	private static void quad(PoseStack.Pose pose, VertexConsumer vc, float nx, float ny, float nz, float... c) {
		float[] u = {0, 0, 1, 1};
		float[] v = {1, 0, 0, 1};
		for (int i = 0; i < 4; i++) {
			vc.addVertex(pose, c[i * 3], c[i * 3 + 1], c[i * 3 + 2]).setColor(-1).setUv(u[i], v[i])
					.setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
		}
	}
}
