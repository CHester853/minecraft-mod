package io.github.chester853.deathwaypoint;

import java.util.Locale;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/** Pure helpers for pointing the player home: portal spot, arrow and the HUD's text pieces. */
public final class Guide {
	/** Clockwise from straight ahead, one per 45°. */
	private static final String[] ARROWS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};

	private Guide() {
	}

	/** Where a portal in the player's dimension would lead near the death spot; empty unless Nether ↔ Overworld. */
	public static Optional<BlockPos> portalSpot(ResourceKey<Level> deathDim, BlockPos death, ResourceKey<Level> playerDim) {
		if (deathDim == Level.NETHER && playerDim == Level.OVERWORLD) {
			return Optional.of(new BlockPos(death.getX() * 8, death.getY(), death.getZ() * 8));
		}
		if (deathDim == Level.OVERWORLD && playerDim == Level.NETHER) {
			return Optional.of(new BlockPos(Math.floorDiv(death.getX(), 8), death.getY(), Math.floorDiv(death.getZ(), 8)));
		}
		return Optional.empty();
	}

	/** Direction of the target relative to where the player faces; Minecraft yaw 0 faces +Z and grows to the right. */
	public static String arrow(double px, double pz, float yawDegrees, double tx, double tz) {
		double target = Math.toDegrees(Math.atan2(-(tx - px), tz - pz));
		double relative = Mth.wrapDegrees(target - yawDegrees);
		return ARROWS[Math.floorMod(Math.round(relative / 45), 8)];
	}

	public static String distance(double px, double pz, double tx, double tz) {
		return String.format(Locale.ROOT, "%,d m", Math.round(Math.hypot(tx - px, tz - pz)));
	}

	public static String clock(int ticks) {
		int seconds = (ticks + 19) / 20;
		return String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
	}

	public static String dimensionName(ResourceKey<Level> dim) {
		if (dim == Level.OVERWORLD) return "Overworld";
		if (dim == Level.NETHER) return "Nether";
		if (dim == Level.END) return "End";
		return dim.identifier().getPath();
	}
}
