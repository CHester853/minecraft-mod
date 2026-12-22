package io.github.chester853.deathwaypoint.mixin;

import io.github.chester853.deathwaypoint.DeathWaypointMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Death drops carry no thrower in 26.4, so the items spawned while the death drops the inventory are collected here. */
@Mixin(Player.class)
abstract class PlayerMixin {
	@Inject(method = "dropEquipment", at = @At("HEAD"))
	private void deathWaypoint$startCollecting(ServerLevel level, CallbackInfo ci) {
		DeathWaypointMod.startCollecting();
	}

	@Inject(method = "dropEquipment", at = @At("RETURN"))
	private void deathWaypoint$finishCollecting(ServerLevel level, CallbackInfo ci) {
		if ((Object) this instanceof ServerPlayer player) DeathWaypointMod.finishCollecting(player);
	}
}
