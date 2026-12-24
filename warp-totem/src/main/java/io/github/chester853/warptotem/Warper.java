package io.github.chester853.warptotem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import io.github.chester853.warptotem.OpenMenuPayload.Row;
import io.github.chester853.warptotem.OpenMenuPayload.Status;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Server side of the destination menu and the warp. */
public final class Warper {
	private static final DustParticleOptions TEAL = new DustParticleOptions(0x86E8D3, 1.0f);
	/** North, east, south, west: matches {@link Route#firstSafeSide} and {@link Route#yawFacingAway}. */
	private static final Direction[] SIDES = { Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST };

	static final Comparator<Row> ORDER = Comparator.comparingInt(Row::distance).thenComparing(Row::name);

	/** {@code feet} is the side block, {@code y} the floor's real top, {@code side} an index into N, E, S, W. */
	public record Landing(BlockPos feet, double y, int side) {
	}

	private Warper() {
	}

	private static double distance(BlockPos a, BlockPos b) {
		return Math.sqrt(a.distSqr(b));
	}

	private static boolean isLowerTotem(ServerLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return state.is(WarpTotemMod.WARP_TOTEM) && state.getValue(WarpTotemBlock.HALF) == DoubleBlockHalf.LOWER;
	}

	/** True when the totem and its four side blocks are in loaded chunks, so inspecting them loads nothing. */
	private static boolean surroundingsLoaded(ServerLevel level, BlockPos lower) {
		if (!level.hasChunkAt(lower)) return false;
		for (Direction d : SIDES) {
			if (!level.hasChunkAt(lower.relative(d))) return false;
		}
		return true;
	}

	/** One row per other totem. Never loads chunks; may drop stale totems from the network. */
	public static List<Row> rows(ServerPlayer player, BlockPos source) {
		ServerLevel level = player.level();
		TotemNetwork network = TotemNetwork.get(level);
		int food = player.getFoodData().getFoodLevel();
		boolean free = player.isCreative() || player.isSpectator();
		List<Row> rows = new ArrayList<>();
		for (TotemNetwork.Totem totem : List.copyOf(network.all().values())) {
			BlockPos pos = totem.pos();
			if (pos.equals(source)) continue;
			boolean loaded = surroundingsLoaded(level, pos);
			if (level.hasChunkAt(pos) && !isLowerTotem(level, pos)) {
				network.remove(pos);
				continue;
			}
			double distance = distance(source, pos);
			int cost = Route.foodCost(distance);
			Status status;
			if (loaded && landing(level, pos) == null) status = Status.BLOCKED;
			else status = Route.canAfford(free, food, cost) ? Status.OK : Status.TOO_HUNGRY;
			rows.add(new Row(pos, totem.name(), (int) Math.round(distance), Route.drumsticks(distance), status));
		}
		rows.sort(ORDER);
		return rows;
	}

	public static void openMenu(ServerPlayer player, BlockPos source) {
		ServerLevel level = player.level();
		TotemNetwork.Totem totem = TotemNetwork.get(level).all().get(source);
		if (totem == null || !ServerPlayNetworking.canSend(player, OpenMenuPayload.TYPE)) return;
		ServerPlayNetworking.send(player, new OpenMenuPayload(source, totem.name(), rows(player, source)));
		level.playSound(null, source.getX() + 0.5, source.getY() + 0.5, source.getZ() + 0.5, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1f, 1f);
	}

	/** First safe side of the totem at {@code lower} (N, E, S, W), or null. Reads blocks, so the chunks must be loaded. */
	public static @Nullable Landing landing(ServerLevel level, BlockPos lower) {
		boolean[] safe = new boolean[4];
		double[] top = new double[4];
		for (int i = 0; i < 4; i++) {
			BlockPos side = lower.relative(SIDES[i]);
			BlockPos floor = side.below();
			if (level.isOutsideBuildHeight(floor)) continue;
			VoxelShape floorShape = level.getBlockState(floor).getCollisionShape(level, floor);
			if (floorShape.isEmpty() || !clearAbove(level, floor, floorShape.max(Direction.Axis.Y))) continue;
			safe[i] = true;
			top[i] = floor.getY() + floorShape.max(Direction.Axis.Y);
		}
		int i = Route.firstSafeSide(safe);
		return i < 0 ? null : new Landing(lower.relative(SIDES[i]), top[i], i);
	}

	// Copied from warp-compass: every block the player would overlap above the floor is clear and inside the world.
	private static boolean clearAbove(ServerLevel level, BlockPos floor, double floorTop) {
		int headroom = (int) Math.ceil(floorTop + 1.8) - 1;
		for (int k = 1; k <= headroom; k++) {
			BlockPos pos = floor.above(k);
			if (level.isOutsideBuildHeight(pos) || !clear(level, pos)) return false;
		}
		return true;
	}

	private static boolean clear(ServerLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return state.getCollisionShape(level, pos).isEmpty() && state.getFluidState().isEmpty() && !state.is(BlockTags.FIRE);
	}

	/** Trust boundary: a modified client may send any source and target, so every check is repeated here. */
	public static void warp(ServerPlayer player, BlockPos source, BlockPos target) {
		ServerLevel level = player.level();
		TotemNetwork network = TotemNetwork.get(level);
		if (!network.contains(source) || player.getEyePosition().distanceToSqr(Vec3.atCenterOf(source)) > Route.USE_RANGE * Route.USE_RANGE) {
			player.sendOverlayMessage(Component.literal("Too far from the totem"));
			return;
		}
		if (target.equals(source) || !network.contains(target)) return;
		level.getChunkAt(target); // loads the chunk on purpose: the click is the player's request to go there
		if (!isLowerTotem(level, target)) {
			network.remove(target);
			player.sendOverlayMessage(Component.literal("That totem is gone"));
			return;
		}
		Landing landing = landing(level, target);
		if (landing == null) {
			player.sendOverlayMessage(Component.literal("That totem is blocked"));
			return;
		}
		boolean free = player.isCreative() || player.isSpectator();
		int food = player.getFoodData().getFoodLevel();
		int cost = Route.foodCost(distance(source, target));
		if (!Route.canAfford(free, food, cost)) {
			player.sendOverlayMessage(Component.literal("Too hungry"));
			return;
		}
		double fromX = player.getX(), fromY = player.getY(), fromZ = player.getZ();
		double x = landing.feet().getX() + 0.5, z = landing.feet().getZ() + 0.5;
		if (!player.teleportTo(level, x, landing.y(), z, Set.of(), Route.yawFacingAway(landing.side()), 0f, true)) return;
		level.sendParticles(TEAL, fromX, fromY + 1, fromZ, 40, 0.4, 0.8, 0.4, 0.1);
		level.playSound(null, fromX, fromY, fromZ, SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS, 1f, 1f);
		player.resetFallDistance();
		player.setDeltaMovement(Vec3.ZERO);
		level.playSound(null, x, landing.y(), z, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.PLAYERS, 1f, 1f);
		if (!free) {
			int left = food - cost;
			player.getFoodData().setFoodLevel(left);
			player.getFoodData().setSaturation(Math.min(player.getFoodData().getSaturationLevel(), left));
		}
	}
}
