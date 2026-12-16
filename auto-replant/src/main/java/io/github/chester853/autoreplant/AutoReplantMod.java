package io.github.chester853.autoreplant;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class AutoReplantMod implements ModInitializer {
	public static final String MOD_ID = "auto-replant";

	/** Young-crop protection, per player. Saved with the player and kept through death. */
	public static final AttachmentType<Boolean> PROTECT = AttachmentRegistry.<Boolean>builder()
			.persistent(Codec.BOOL)
			.copyOnDeath()
			.initializer(() -> true)
			.buildAndRegister(Identifier.fromNamespaceAndPath(MOD_ID, "protect"));

	/** Replants waiting for the end of the tick. Server thread only. */
	private static final List<Runnable> PENDING = new ArrayList<>();

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.serverboundPlay().register(ProtectPayload.TYPE, ProtectPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(ProtectPayload.TYPE, ProtectPayload.STREAM_CODEC);

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sendSetting(handler.player));
		ServerPlayNetworking.registerGlobalReceiver(ProtectPayload.TYPE, (payload, context) -> {
			context.player().setAttached(PROTECT, payload.on());
			sendSetting(context.player());
		});

		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) ->
				player.isCreative() || !Crops.blocksBreak(state, protectOn(player)));
		// AFTER fires before the game spawns the drops, so wait for the end of the tick to find the seed in them.
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (level instanceof ServerLevel server && !player.isCreative()) {
				PENDING.add(() -> replant(server, player, pos, state));
			}
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (PENDING.isEmpty()) return;
			List<Runnable> now = List.copyOf(PENDING);
			PENDING.clear();
			now.forEach(Runnable::run);
		});
	}

	private static void sendSetting(ServerPlayer player) {
		if (ServerPlayNetworking.canSend(player, ProtectPayload.TYPE)) {
			ServerPlayNetworking.send(player, new ProtectPayload(player.getAttachedOrCreate(PROTECT)));
		}
	}

	/** Players without the mod have no toggle, so protection never applies to them. */
	private static boolean protectOn(Player player) {
		return player instanceof ServerPlayer sp
				&& ServerPlayNetworking.canSend(sp, ProtectPayload.TYPE)
				&& sp.getAttachedOrCreate(PROTECT);
	}

	private static void replant(ServerLevel level, Player player, BlockPos pos, BlockState broken) {
		Item seed = Crops.seed(broken);
		if (seed == null || !Crops.isGrown(broken)) return;
		BlockState young = broken.getBlock().defaultBlockState();
		// Check before taking a seed, so a failed replant never costs one.
		if (!level.getBlockState(pos).isAir() || !young.canSurvive(level, pos)) return;
		if (!takeFromDrops(level, pos, seed) && !takeFromInventory(player.getInventory(), seed)) return;
		level.setBlockAndUpdate(pos, young);
	}

	private static boolean takeFromDrops(ServerLevel level, BlockPos pos, Item seed) {
		for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(0.5),
				e -> e.getItem().is(seed))) {
			ItemStack stack = drop.getItem();
			// setItem (not shrink in place) so the new count syncs to clients.
			if (stack.getCount() > 1) drop.setItem(stack.copyWithCount(stack.getCount() - 1));
			else drop.discard();
			return true;
		}
		return false;
	}

	private static boolean takeFromInventory(Inventory inv, Item seed) {
		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack stack = inv.getItem(i);
			if (stack.is(seed)) {
				stack.shrink(1);
				return true;
			}
		}
		return false;
	}
}
