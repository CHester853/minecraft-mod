package io.github.chester853.warptotem;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Every warp totem in one dimension, keyed by its lower-half position. */
public class TotemNetwork extends SavedData {
	public record Totem(BlockPos pos, String name) {
		public static final Codec<Totem> CODEC = RecordCodecBuilder.create(i -> i.group(
				BlockPos.CODEC.fieldOf("pos").forGetter(Totem::pos),
				Codec.STRING.fieldOf("name").forGetter(Totem::name)).apply(i, Totem::new));
	}

	public static final Codec<TotemNetwork> CODEC = Totem.CODEC.listOf().fieldOf("totems")
			.xmap(TotemNetwork::new, TotemNetwork::list).codec();

	// shortcut: no mod datafixer type exists, so reuse a generic one (no-op at the current data version); revisit if the format changes.
	public static final SavedDataType<TotemNetwork> TYPE = new SavedDataType<>(
			Identifier.fromNamespaceAndPath(WarpTotemMod.MOD_ID, "network"), TotemNetwork::new, CODEC,
			DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

	private final Map<BlockPos, Totem> totems = new HashMap<>();

	public TotemNetwork() {
	}

	private TotemNetwork(List<Totem> saved) {
		saved.forEach(t -> totems.put(t.pos(), t));
	}

	public static TotemNetwork get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(TYPE);
	}

	private List<Totem> list() {
		return new ArrayList<>(totems.values());
	}

	public Map<BlockPos, Totem> all() {
		return Collections.unmodifiableMap(totems);
	}

	public Collection<String> namesExcept(BlockPos pos) {
		return totems.values().stream().filter(t -> !t.pos().equals(pos)).map(Totem::name).toList();
	}

	/** Adds or renames the totem at {@code lower}; false (and no change) if another totem already has that name. */
	public boolean put(BlockPos lower, String name) {
		if (Route.nameTaken(name, namesExcept(lower))) return false;
		totems.put(lower, new Totem(lower, name));
		setDirty();
		return true;
	}

	public void remove(BlockPos lower) {
		if (totems.remove(lower) != null) setDirty();
	}

	public boolean contains(BlockPos lower) {
		return totems.containsKey(lower);
	}
}
