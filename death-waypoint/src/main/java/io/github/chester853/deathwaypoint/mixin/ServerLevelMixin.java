package io.github.chester853.deathwaypoint.mixin;

import io.github.chester853.deathwaypoint.DeathWaypointMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {
	@Inject(method = "addFreshEntity", at = @At("RETURN"))
	private void deathWaypoint$collect(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && entity instanceof ItemEntity item) DeathWaypointMod.collect(item);
	}
}
