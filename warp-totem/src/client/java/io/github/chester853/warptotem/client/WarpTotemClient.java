package io.github.chester853.warptotem.client;

import io.github.chester853.warptotem.OpenMenuPayload;
import io.github.chester853.warptotem.OpenNamePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class WarpTotemClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(OpenNamePayload.TYPE, (payload, context) ->
				context.client().setScreenAndShow(new NameScreen(payload.lower(), payload.current(), payload.taken())));
		ClientPlayNetworking.registerGlobalReceiver(OpenMenuPayload.TYPE, (payload, context) ->
				context.client().setScreenAndShow(new MenuScreen(payload)));
	}
}
