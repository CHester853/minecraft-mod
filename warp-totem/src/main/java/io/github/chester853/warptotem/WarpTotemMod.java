package io.github.chester853.warptotem;

import java.util.Set;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

public class WarpTotemMod implements ModInitializer {
	public static final String MOD_ID = "warp-totem";

	private static final Identifier ID = Identifier.fromNamespaceAndPath(MOD_ID, "warp_totem");

	// Obsidian-like: creepers and TNT (resistance 1200) can't break it.
	public static final Block WARP_TOTEM = Registry.register(BuiltInRegistries.BLOCK, ID,
			new WarpTotemBlock(BlockBehaviour.Properties.of()
					.setId(ResourceKey.create(Registries.BLOCK, ID))
					.destroyTime(5.0f).explosionResistance(1200.0f)
					.sound(BlockSoundSets.STONE).requiresCorrectToolForDrops().noOcclusion().pushReaction(PushReaction.IMMOVEABLE)));

	public static final Item WARP_TOTEM_ITEM = Registry.register(BuiltInRegistries.ITEM, ID,
			new BlockItem(WARP_TOTEM, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ID)).useBlockDescriptionPrefix()));

	public static final BlockEntityType<WarpTotemBlockEntity> BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, ID,
			new BlockEntityType<>(WarpTotemBlockEntity::new, Set.of(WARP_TOTEM)));

	@Override
	public void onInitialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
				.register(output -> output.insertAfter(Items.LODESTONE, WARP_TOTEM_ITEM));
	}
}
