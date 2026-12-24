package io.github.chester853.mapdistance;

import java.util.Collection;
import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;

import net.minecraft.world.item.component.MapDecorations;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;

/** A treasure or camp marker at block {@code x, z}, as stored in the map's {@code MAP_DECORATIONS}. */
public record Target(String label, double x, double z) {
	/** The nearest buried treasure or abandoned camp marker; every other marker is ignored. */
	public static Optional<Target> pick(Collection<MapDecorations.Entry> entries, double px, double pz) {
		return entries.stream()
				.map(e -> e.type().is(MapDecorationTypes.RED_X) ? new Target("Treasure", e.x(), e.z())
						: e.type().is(MapDecorationTypes.ABANDONED_CAMP) ? new Target("Camp", e.x(), e.z()) : null)
				.filter(t -> t != null)
				.min(Comparator.comparingDouble(t -> t.blocks(px, pz)));
	}

	/** Horizontal distance to the centre of the target block. */
	public long blocks(double px, double pz) {
		return Math.round(Math.hypot(x + 0.5 - px, z + 0.5 - pz));
	}

	public String text(double px, double pz) {
		long n = blocks(px, pz);
		return label + ": " + String.format(Locale.ROOT, "%,d", n) + (n == 1 ? " block" : " blocks");
	}
}
