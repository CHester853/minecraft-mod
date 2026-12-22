package io.github.chester853.deathwaypoint.mixin;

import io.github.chester853.deathwaypoint.DeathWaypointMod;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Observes only. Both hooks run before the entity is discarded, so the unload event no longer sees it as tracked. */
@Mixin(ItemEntity.class)
abstract class ItemEntityMixin {
	@Inject(method = "playerTouch", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/item/ItemEntity;discard()V"))
	private void deathWaypoint$pickedUp(Player player, CallbackInfo ci) {
		DeathWaypointMod.onPickedUp((ItemEntity) (Object) this);
	}

	@Inject(method = "merge(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/world/item/ItemStack;)V",
			at = @At("HEAD"))
	private static void deathWaypoint$merged(ItemEntity toItem, ItemStack toStack, ItemEntity fromItem, ItemStack fromStack,
			CallbackInfo ci) {
		// Same room calculation as vanilla's merge: when everything fits, fromItem is about to be discarded.
		int room = Math.min(toStack.getMaxStackSize(), 64) - toStack.getCount();
		if (fromStack.getCount() <= room) DeathWaypointMod.onMerged(fromItem, toItem);
	}
}
