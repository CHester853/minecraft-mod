package io.github.chester853.warptotem;

import java.util.ArrayList;
import java.util.Set;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;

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

		PayloadTypeRegistry.clientboundPlay().register(OpenNamePayload.TYPE, OpenNamePayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(NamePayload.TYPE, NamePayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(OpenMenuPayload.TYPE, OpenMenuPayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(WarpPayload.TYPE, WarpPayload.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(WarpPayload.TYPE, (payload, context) -> Warper.warp(context.player(), payload.source(), payload.target()));
		// Fabric runs play-payload handlers on the server thread.
		ServerPlayNetworking.registerGlobalReceiver(NamePayload.TYPE, (payload, context) -> rename(context.player(), payload));
	}

	/** Opens the name screen on {@code player}'s client for the totem at {@code lower}, if it is registered. */
	static void openNameScreen(ServerPlayer player, ServerLevel level, BlockPos lower) {
		TotemNetwork network = TotemNetwork.get(level);
		TotemNetwork.Totem totem = network.all().get(lower);
		if (totem == null || !ServerPlayNetworking.canSend(player, OpenNamePayload.TYPE)) return;
		ServerPlayNetworking.send(player, new OpenNamePayload(lower, totem.name(), new ArrayList<>(network.namesExcept(lower))));
	}

	private static void rename(ServerPlayer player, NamePayload payload) {
		ServerLevel level = player.level();
		BlockPos lower = payload.lower();
		TotemNetwork network = TotemNetwork.get(level);
		if (!network.contains(lower) || player.getEyePosition().distanceToSqr(Vec3.atCenterOf(lower)) > Route.USE_RANGE * Route.USE_RANGE) return;
		String name = payload.name() == null ? "" : Route.cleanName(payload.name());
		if (name.isEmpty() || network.put(lower, name)) return;
		player.sendOverlayMessage(Component.literal("Name already used"));
		openNameScreen(player, level, lower);
	}
}
