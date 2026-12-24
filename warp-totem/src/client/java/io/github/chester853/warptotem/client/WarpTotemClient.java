package io.github.chester853.warptotem.client;

import io.github.chester853.warptotem.OpenMenuPayload;
import io.github.chester853.warptotem.OpenNamePayload;
import net.fabricmc.api.ClientModInitializer;
import io.github.chester853.warptotem.WarpTotemBlockEntity;
import io.github.chester853.warptotem.WarpTotemMod;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

public class WarpTotemClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockEntityRendererProvider<WarpTotemBlockEntity, WarpTotemRenderer.State> renderer = WarpTotemRenderer::new;
		Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Identifier.fromNamespaceAndPath(WarpTotemMod.MOD_ID, "warp_totem"), renderer);
		ClientPlayNetworking.registerGlobalReceiver(OpenNamePayload.TYPE, (payload, context) ->
				context.client().setScreenAndShow(new NameScreen(payload.lower(), payload.current(), payload.taken())));
		ClientPlayNetworking.registerGlobalReceiver(OpenMenuPayload.TYPE, (payload, context) ->
				context.client().setScreenAndShow(new MenuScreen(payload)));
	}
}
