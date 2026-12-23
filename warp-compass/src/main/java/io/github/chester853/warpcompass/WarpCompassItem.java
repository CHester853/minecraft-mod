package io.github.chester853.warpcompass;

import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WarpCompassItem extends Item {
	private static final DustParticleOptions TEAL = new DustParticleOptions(0x86E8D3, 1.0f);
	private static final DustParticleOptions DARK_TEAL = new DustParticleOptions(0x2C8C80, 1.0f);

	public WarpCompassItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player.isShiftKeyDown()) {
			if (!level.isClientSide()) mark(level, player, stack);
			return InteractionResult.SUCCESS;
		}
		GlobalPos spot = stack.get(WarpCompassMod.SPOT);
		Warp.Start start = Warp.canStart(spot != null, spot != null && spot.dimension().equals(level.dimension()));
		if (start != Warp.Start.OK) {
			if (!level.isClientSide()) player.sendOverlayMessage(Component.literal(
					start == Warp.Start.UNMARKED ? "No spot marked" : "Spot is in another dimension"));
			return InteractionResult.FAIL;
		}
		player.startUsingItem(hand);
		return InteractionResult.CONSUME;
	}

	private static void mark(Level level, Player player, ItemStack stack) {
		stack.set(WarpCompassMod.SPOT, GlobalPos.of(level.dimension(), player.getOnPos()));
		stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
		player.sendOverlayMessage(Component.literal("Warp spot marked"));
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.PLAYERS, 1f, 1f);
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity entity) {
		return Warp.HOLD_TICKS;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.BOW;
	}

	@Override
	public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
		if (!(level instanceof ServerLevel server)) return;
		int t = Warp.HOLD_TICKS - remaining;
		double x = entity.getX(), y = entity.getY(), z = entity.getZ();
		if (Warp.chimeAt(t)) server.playSound(null, x, y, z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1f, Warp.chimePitch(t));
		if (t == Warp.SHIMMER_TICK) server.playSound(null, x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1f, 1.2f);

		// Spiral: points climbing around the player, more of them as the charge builds.
		int spiral = 1 + t / 25;
		for (int i = 0; i < spiral; i++) {
			double a = (t * 0.35) + i * (Math.PI * 2 / spiral);
			double h = ((t * 0.05) + i * 0.4) % 2.0;
			server.sendParticles(i % 2 == 0 ? TEAL : DARK_TEAL, x + Math.cos(a) * 0.8, y + h, z + Math.sin(a) * 0.8, 1, 0, 0, 0, 0);
		}
		// Ground ring shrinking to the player's feet.
		double r = Warp.ringRadius(t);
		for (int i = 0; i < 16; i++) {
			double a = i * (Math.PI * 2 / 16);
			server.sendParticles(TEAL, x + Math.cos(a) * r, y + 0.05, z + Math.sin(a) * r, 1, 0, 0, 0, 0);
		}
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (!(level instanceof ServerLevel server)) return stack;
		GlobalPos spot = stack.get(WarpCompassMod.SPOT);
		if (spot == null || !spot.dimension().equals(level.dimension())) return stack;
		BlockPos floor = spot.pos();
		VoxelShape floorShape = server.getBlockState(floor).getCollisionShape(server, floor);
		if (floorShape.isEmpty() || !clearAbove(server, floor, floorShape.max(Direction.Axis.Y))) {
			if (entity instanceof Player player) player.sendOverlayMessage(Component.literal("Spot is blocked"));
			return stack;
		}
		server.sendParticles(TEAL, entity.getX(), entity.getY() + 1, entity.getZ(), 40, 0.4, 0.8, 0.4, 0.1);
		double tx = floor.getX() + 0.5, ty = Warp.arrivalY(floor.getY(), floorShape.max(Direction.Axis.Y)), tz = floor.getZ() + 0.5;
		entity.teleportTo(server, tx, ty, tz, Set.of(), entity.getYRot(), entity.getXRot(), true);
		entity.resetFallDistance();
		entity.setDeltaMovement(Vec3.ZERO);
		server.playSound(null, tx, ty, tz, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.PLAYERS, 1f, 1f);
		// After the teleport, so the last point of durability still gets you home.
		stack.hurtAndBreak(1, entity, entity.getUsedItemHand());
		return stack;
	}

	/** Every block the player would overlap above the floor is clear and inside the world. */
	private static boolean clearAbove(ServerLevel level, BlockPos floor, double floorTop) {
		for (int k = 1; k <= Warp.headroomBlocks(floorTop); k++) {
			BlockPos pos = floor.above(k);
			if (level.isOutsideBuildHeight(pos) || !clear(level, pos)) return false;
		}
		return true;
	}

	private static boolean clear(ServerLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return state.getCollisionShape(level, pos).isEmpty() && state.getFluidState().isEmpty() && !state.is(BlockTags.FIRE);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
		GlobalPos spot = stack.get(WarpCompassMod.SPOT);
		if (spot == null) {
			tooltip.accept(Component.literal("Not marked").withStyle(ChatFormatting.GRAY));
			return;
		}
		BlockPos p = spot.pos();
		tooltip.accept(Component.literal("Spot: " + p.getX() + ", " + p.getY() + ", " + p.getZ()).withStyle(ChatFormatting.GRAY));
		tooltip.accept(Component.literal(spot.dimension().identifier().toString()).withStyle(ChatFormatting.GRAY));
	}
}
