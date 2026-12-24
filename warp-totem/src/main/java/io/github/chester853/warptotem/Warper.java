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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Server side of the destination menu and the warp. */
public final class Warper {
	private static final DustParticleOptions TEAL = new DustParticleOptions(0x86E8D3, 1.0f);
	/** North, east, south, west: matches {@link Route#firstSafeSide} and {@link Route#yawFacingAway}. */
	private static final Direction[] SIDES = { Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST };

	/** Leashed animals land within this many blocks of the totem, horizontally. */
	private static final int SPOT_RANGE = 3;
	/** Spot offsets around the totem base (Y -1 to +1), nearest first. */
	private static final List<BlockPos> SPOT_OFFSETS = BlockPos.betweenClosedStream(-SPOT_RANGE, -1, -SPOT_RANGE, SPOT_RANGE, 1, SPOT_RANGE)
			.map(BlockPos::immutable).sorted(Comparator.comparingDouble(o -> o.distSqr(BlockPos.ZERO))).toList();
	/** Chunks checked before reading blocks in the menu: the spot square plus room for a wide ride. */
	// shortcut: covers vanilla entities up to 4 blocks wide (happy ghast), grow it if a wider rideable or leashable appears.
	private static final int AREA_RADIUS = 5;

	static final Comparator<Row> ORDER = Comparator.comparingInt(Row::distance).thenComparing(Row::name);

	/** {@code pos} is where the mover's feet go, {@code box} the space it takes there, {@code side} an index into N, E, S, W. */
	public record Landing(Vec3 pos, AABB box, int side) {
	}

	/** Who travels: the ride (root vehicle, with everything on it) or null, and the animals leashed to the player. */
	record Party(@Nullable Entity ride, List<Entity> leashed, Route.RideKind kind, boolean otherPlayerAboard) {
		Entity mover(ServerPlayer player) {
			return ride != null ? ride : player;
		}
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

	/** True when every chunk the landing and spot search can read is loaded, so inspecting them loads nothing. */
	private static boolean surroundingsLoaded(ServerLevel level, BlockPos lower) {
		return level.hasChunksAt(lower.getX() - AREA_RADIUS, lower.getZ() - AREA_RADIUS, lower.getX() + AREA_RADIUS, lower.getZ() + AREA_RADIUS);
	}

	static Party party(ServerPlayer player) {
		Entity root = player.getRootVehicle();
		Entity ride = root == player ? null : root;
		Route.RideKind kind = ride == null ? Route.RideKind.NONE : ride instanceof LivingEntity ? Route.RideKind.ANIMAL : Route.RideKind.VEHICLE;
		// Vanilla's 32-block box around the player. Anything in the ride's stack (the ride itself included) travels with the ride.
		List<Entity> leashed = Leashable.leashableLeashedTo(player).stream().map(Entity.class::cast)
				.filter(e -> e.getRootVehicle() != root).toList();
		// A leashed horse or boat moves its riders too, so another player on one refuses the warp like one on the ride.
		boolean otherPlayerAboard = ride instanceof Player;
		List<Entity> stacks = new ArrayList<>(leashed);
		if (ride != null) stacks.add(ride);
		for (Entity stack : stacks) {
			for (Entity e : stack.getIndirectPassengers()) {
				if (e instanceof Player && e != player) otherPlayerAboard = true;
			}
		}
		return new Party(ride, leashed, kind, otherPlayerAboard);
	}

	/** Landing for the mover, then a spot for every leashed animal; null if anyone has no room. Reads blocks. */
	private static @Nullable List<Vec3> spotsFor(ServerLevel level, BlockPos lower, Party party, @Nullable Landing landing) {
		return landing == null ? null : spots(level, lower, landing.box(), party.leashed());
	}

	/** One row per other totem. Never loads chunks; may drop stale totems from the network. */
	public static List<Row> rows(ServerPlayer player, BlockPos source) {
		ServerLevel level = player.level();
		TotemNetwork network = TotemNetwork.get(level);
		int food = player.getFoodData().getFoodLevel();
		boolean free = player.isCreative() || player.isSpectator();
		Party party = party(player);
		Entity mover = party.mover(player);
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
			int cost = Route.partyFoodCost(distance, party.kind(), party.leashed().size());
			Status status;
			if (loaded && spotsFor(level, pos, party, landing(level, pos, mover)) == null) status = Status.BLOCKED;
			else status = Route.canAfford(free, food, cost) ? Status.OK : Status.TOO_HUNGRY;
			rows.add(new Row(pos, totem.name(), (int) Math.round(distance), Route.partyDrumsticks(distance, party.kind(), party.leashed().size()), status));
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

	/**
	 * First side of the totem at {@code lower} (N, E, S, W) where the mover's box fits, or null. A box wider than a block is
	 * pushed out until it touches the totem's face. Reads blocks, so the chunks must be loaded.
	 */
	public static @Nullable Landing landing(ServerLevel level, BlockPos lower, Entity mover) {
		EntityDimensions size = mover.getDimensions(Pose.STANDING);
		double out = 0.5 + Math.max(0.5, size.width() / 2);
		boolean[] safe = new boolean[4];
		Landing[] found = new Landing[4];
		for (int i = 0; i < 4; i++) {
			Vec3 centre = Vec3.atBottomCenterOf(lower).add(SIDES[i].getStepX() * out, 0, SIDES[i].getStepZ() * out);
			found[i] = fit(level, mover, size, stackHeight(mover, size), centre, null);
			safe[i] = found[i] != null;
		}
		int i = Route.firstSafeSide(safe);
		return i < 0 ? null : new Landing(found[i].pos(), found[i].box(), i);
	}

	/**
	 * A free spot within {@link #SPOT_RANGE} of the totem for each animal, in order, nearest first; null if any animal has
	 * none. Spots never overlap {@code taken} or each other. Reads blocks.
	 */
	static @Nullable List<Vec3> spots(ServerLevel level, BlockPos lower, AABB taken, List<Entity> leashed) {
		List<AABB> used = new ArrayList<>(List.of(taken));
		List<Vec3> spots = new ArrayList<>();
		for (Entity animal : leashed) {
			EntityDimensions size = animal.getDimensions(Pose.STANDING);
			Landing spot = null;
			for (BlockPos offset : SPOT_OFFSETS) {
				spot = fit(level, animal, size, stackHeight(animal, size), Vec3.atBottomCenterOf(lower.offset(offset)), used);
				if (spot != null) break;
			}
			if (spot == null) return null;
			used.add(spot.box());
			spots.add(spot.pos());
		}
		return spots;
	}

	/** Height from the entity's feet to the top of everything riding it, so a rider's head gets room too. */
	private static double stackHeight(Entity entity, EntityDimensions size) {
		double height = size.height();
		for (Entity e : entity.getIndirectPassengers()) height = Math.max(height, e.getBoundingBox().maxY - entity.getY());
		return height;
	}

	/**
	 * The mover standing on the floor block under {@code centre}: solid floor, box clear of blocks, fluid and fire, and not
	 * overlapping {@code used}. Null when it doesn't fit. The side in the result is unused.
	 */
	private static @Nullable Landing fit(ServerLevel level, Entity mover, EntityDimensions size, double height, Vec3 centre,
			@Nullable List<AABB> used) {
		BlockPos floor = BlockPos.containing(centre).below();
		if (level.isOutsideBuildHeight(floor)) return null;
		VoxelShape floorShape = level.getBlockState(floor).getCollisionShape(level, floor);
		if (floorShape.isEmpty()) return null;
		Vec3 feet = new Vec3(centre.x, floor.getY() + floorShape.max(Direction.Axis.Y), centre.z);
		AABB box = size.makeBoundingBox(feet).setMaxY(feet.y + height);
		AABB inner = box.deflate(1.0E-7); // touching the floor or the totem's face is fine
		if (level.isOutsideBuildHeight(BlockPos.containing(feet.x, box.maxY, feet.z))) return null;
		if (used != null && used.stream().anyMatch(inner::intersects)) return null;
		if (!level.noBlockCollision(mover, inner) || level.containsAnyLiquid(inner)
				|| level.getBlockStates(inner).anyMatch(s -> s.is(BlockTags.FIRE))) return null;
		return new Landing(feet, box, -1);
	}

	private static void settle(Entity e) {
		e.resetFallDistance();
		e.setDeltaMovement(Vec3.ZERO);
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
		// Loads the whole landing area on purpose (the click is the player's request to go there): collision checks treat unloaded chunks as empty.
		for (int cx = (target.getX() - AREA_RADIUS) >> 4; cx <= (target.getX() + AREA_RADIUS) >> 4; cx++) {
			for (int cz = (target.getZ() - AREA_RADIUS) >> 4; cz <= (target.getZ() + AREA_RADIUS) >> 4; cz++) level.getChunk(cx, cz);
		}
		if (!isLowerTotem(level, target)) {
			network.remove(target);
			player.sendOverlayMessage(Component.literal("That totem is gone"));
			return;
		}
		Party party = party(player);
		if (party.otherPlayerAboard()) {
			player.sendOverlayMessage(Component.literal("Another player is aboard"));
			return;
		}
		Entity mover = party.mover(player);
		Landing landing = landing(level, target, mover);
		List<Vec3> spots = spotsFor(level, target, party, landing);
		if (landing == null || spots == null) {
			player.sendOverlayMessage(Component.literal("That totem is blocked"));
			return;
		}
		boolean free = player.isCreative() || player.isSpectator();
		int food = player.getFoodData().getFoodLevel();
		double distance = distance(source, target);
		if (!Route.canAfford(free, food, Route.partyFoodCost(distance, party.kind(), party.leashed().size()))) {
			player.sendOverlayMessage(Component.literal("Too hungry"));
			return;
		}
		double fromX = player.getX(), fromY = player.getY(), fromZ = player.getZ();
		Vec3 to = landing.pos();
		// Same-level Entity.teleport moves the passengers as passengers, so the player stays mounted (vanilla /tp of a ridden entity).
		if (!mover.teleportTo(level, to.x, to.y, to.z, Set.of(), Route.yawFacingAway(landing.side()), 0f, true)) return;
		level.sendParticles(TEAL, fromX, fromY + 1, fromZ, 40, 0.4, 0.8, 0.4, 0.1);
		level.playSound(null, fromX, fromY, fromZ, SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS, 1f, 1f);
		mover.getSelfAndPassengers().forEach(Warper::settle);
		// Leads only break in the animal's own tick, so moving them in this same tick keeps every lead whole.
		int arrived = 0;
		for (int i = 0; i < spots.size(); i++) {
			Entity animal = party.leashed().get(i);
			Vec3 spot = spots.get(i);
			if (animal.teleportTo(level, spot.x, spot.y, spot.z, Set.of(), animal.getYRot(), animal.getXRot(), true)) {
				((Leashable) animal).setLeashedTo(player, true);
				settle(animal);
				if (animal instanceof PathfinderMob mob) mob.getNavigation().stop();
				arrived++;
			} else {
				((Leashable) animal).dropLeash(); // drops the lead item where the animal stayed
			}
		}
		level.playSound(null, to.x, to.y, to.z, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.PLAYERS, 1f, 1f);
		if (!free) {
			int cost = Route.partyFoodCost(distance, party.kind(), arrived);
			int left = food - cost;
			player.getFoodData().setFoodLevel(left);
			player.getFoodData().setSaturation(Math.min(player.getFoodData().getSaturationLevel(), left));
		}
	}
}
