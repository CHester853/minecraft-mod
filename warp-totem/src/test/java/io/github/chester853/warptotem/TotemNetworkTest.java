package io.github.chester853.warptotem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.minecraft.core.BlockPos;

class TotemNetworkTest {
	private final BlockPos a = new BlockPos(0, 64, 0);
	private final BlockPos b = new BlockPos(10, 64, 0);

	@Test
	void clashWithAnotherTotemIsRefusedIgnoringCase() {
		TotemNetwork n = new TotemNetwork();
		assertTrue(n.put(a, "Home"));
		assertFalse(n.put(b, "home"));
		assertFalse(n.contains(b));
	}

	@Test
	void renamingYourselfIsAllowed() {
		TotemNetwork n = new TotemNetwork();
		n.put(a, "Home");
		assertTrue(n.put(a, "HOME"));
		assertEquals("HOME", n.all().get(a).name());
	}

	@Test
	void removeForgetsIt() {
		TotemNetwork n = new TotemNetwork();
		n.put(a, "Home");
		n.remove(a);
		assertFalse(n.contains(a));
		assertTrue(n.namesExcept(b).isEmpty());
	}
}
