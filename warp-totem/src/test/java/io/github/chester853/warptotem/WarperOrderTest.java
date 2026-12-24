package io.github.chester853.warptotem;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import io.github.chester853.warptotem.OpenMenuPayload.Row;
import io.github.chester853.warptotem.OpenMenuPayload.Status;
import net.minecraft.core.BlockPos;

class WarperOrderTest {
	private static Row row(String name, int distance) {
		return new Row(BlockPos.ZERO, name, distance, 1, Status.OK);
	}

	@Test
	void sortsByDistanceThenName() {
		List<Row> rows = new ArrayList<>(List.of(row("B", 10), row("Z", 5), row("A", 10)));
		rows.sort(Warper.ORDER);
		assertEquals(List.of("Z", "A", "B"), rows.stream().map(Row::name).toList());
	}
}
