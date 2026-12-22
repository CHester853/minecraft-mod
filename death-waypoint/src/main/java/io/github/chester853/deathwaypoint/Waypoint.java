package io.github.chester853.deathwaypoint;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** The latest death that dropped items, and what is known about each of those items. */
public final class Waypoint {
	public enum Outcome { ACTIVE, RECOVERED, LOST }

	/** Last known ticks before despawn ({@code -1} until first seen), and whether it was ageing then. */
	private record Item(UUID id, int ticksLeft, boolean ticking) {
		static final Codec<Item> CODEC = RecordCodecBuilder.create(i -> i.group(
				UUIDUtil.CODEC.fieldOf("id").forGetter(Item::id),
				Codec.INT.fieldOf("ticks_left").forGetter(Item::ticksLeft),
				Codec.BOOL.fieldOf("ticking").forGetter(Item::ticking)).apply(i, Item::new));
	}

	public static final Codec<Waypoint> CODEC = RecordCodecBuilder.create(i -> i.group(
			Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(Waypoint::dimension),
			BlockPos.CODEC.fieldOf("pos").forGetter(Waypoint::pos),
			Item.CODEC.listOf().fieldOf("items").forGetter(w -> List.copyOf(w.items.values())),
			Codec.BOOL.fieldOf("lost").forGetter(w -> w.anyLost)).apply(i, Waypoint::new));

	private final ResourceKey<Level> dimension;
	private final BlockPos pos;
	private final Map<UUID, Item> items = new LinkedHashMap<>();
	private boolean anyLost;

	public Waypoint(ResourceKey<Level> dimension, BlockPos pos, Collection<UUID> ids) {
		this.dimension = dimension;
		this.pos = pos.immutable();
		for (UUID id : ids) items.put(id, new Item(id, -1, false));
	}

	private Waypoint(ResourceKey<Level> dimension, BlockPos pos, List<Item> saved, boolean anyLost) {
		this(dimension, pos, List.of());
		for (Item item : saved) items.put(item.id(), item);
		this.anyLost = anyLost;
	}

	public ResourceKey<Level> dimension() {
		return dimension;
	}

	public BlockPos pos() {
		return pos;
	}

	public Set<UUID> items() {
		return Set.copyOf(items.keySet());
	}

	public void update(UUID id, int ticksLeft, boolean ticking) {
		if (items.containsKey(id)) items.put(id, new Item(id, ticksLeft, ticking));
	}

	/** The item couldn't be found, so its chunk isn't loaded: keep its time, but it isn't ageing. */
	public void markUnloaded(UUID id) {
		Item item = items.get(id);
		if (item != null) items.put(id, new Item(id, item.ticksLeft(), false));
	}

	/** Vanilla stack merging discards {@code from}; its items now live in {@code into}. */
	public void merged(UUID from, UUID into) {
		if (items.remove(from) != null) items.putIfAbsent(into, new Item(into, -1, false));
	}

	public void pickedUp(UUID id) {
		items.remove(id);
	}

	public void lost(UUID id) {
		if (items.remove(id) != null) anyLost = true;
	}

	public int ticksLeft() {
		Item min = smallest();
		return min == null ? -1 : min.ticksLeft();
	}

	public boolean paused() {
		Item min = smallest();
		return min != null && !min.ticking();
	}

	public Outcome outcome() {
		if (!items.isEmpty()) return Outcome.ACTIVE;
		return anyLost ? Outcome.LOST : Outcome.RECOVERED;
	}

	private Item smallest() {
		Item min = null;
		for (Item item : items.values()) {
			if (item.ticksLeft() >= 0 && (min == null || item.ticksLeft() < min.ticksLeft())) min = item;
		}
		return min;
	}
}
