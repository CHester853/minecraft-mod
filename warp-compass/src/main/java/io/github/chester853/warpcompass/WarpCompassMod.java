package io.github.chester853.warpcompass;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class WarpCompassMod implements ModInitializer {
	public static final String MOD_ID = "warp-compass";

	/** The marked spot: the block the player stood on, and its dimension. */
	public static final DataComponentType<GlobalPos> SPOT = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
			Identifier.fromNamespaceAndPath(MOD_ID, "spot"),
			DataComponentType.<GlobalPos>builder().persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC).build());

	private static final ResourceKey<Item> KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "warp_compass"));

	// No enchantable(): the compass must wear out, and the glint must only mean "marked".
	public static final Item WARP_COMPASS = Registry.register(BuiltInRegistries.ITEM, KEY,
			new WarpCompassItem(new Item.Properties().setId(KEY).stacksTo(1).durability(10).repairable(Items.IRON_INGOT)));

	@Override
	public void onInitialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
				.register(output -> output.insertAfter(Items.RECOVERY_COMPASS, WARP_COMPASS));

		// A hit from a mob or player stops the charge, so the compass can't be used to escape a fight.
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			if (entity instanceof ServerPlayer player && player.isUsingItem() && player.getUseItem().is(WARP_COMPASS)
					&& Warp.cancels(source.getEntity() != null, damageTaken, blocked)) {
				player.stopUsingItem();
			}
		});
	}
}
