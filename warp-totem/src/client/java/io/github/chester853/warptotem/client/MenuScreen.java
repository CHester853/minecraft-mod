package io.github.chester853.warptotem.client;

import io.github.chester853.warptotem.OpenMenuPayload;
import io.github.chester853.warptotem.OpenMenuPayload.Row;
import io.github.chester853.warptotem.OpenMenuPayload.Status;
import io.github.chester853.warptotem.WarpPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Lists the other totems in this dimension. Greyed rows are a hint only; the server re-checks the warp. */
public class MenuScreen extends Screen {
	private static final int WHITE = 0xFFFFFFFF;
	private static final int GREY = 0xFF808080;

	private final OpenMenuPayload menu;

	public MenuScreen(OpenMenuPayload menu) {
		super(Component.literal(menu.sourceName()));
		this.menu = menu;
	}

	@Override
	protected void init() {
		TotemList list = addRenderableWidget(new TotemList());
		menu.rows().forEach(row -> list.add(new TotemEntry(row)));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.centeredText(font, title, width / 2, 14, WHITE);
		if (menu.rows().isEmpty()) {
			graphics.centeredText(font, Component.literal("No other totems in this dimension"), width / 2, height / 2, GREY);
		}
	}

	private class TotemList extends ObjectSelectionList<TotemEntry> {
		TotemList() {
			super(MenuScreen.this.minecraft, MenuScreen.this.width, MenuScreen.this.height - 40, 32, 24);
		}

		void add(TotemEntry entry) {
			addEntry(entry);
		}

		@Override
		public int getRowWidth() {
			return Math.min(300, width - 20);
		}
	}

	private class TotemEntry extends ObjectSelectionList.Entry<TotemEntry> {
		private final Row row;

		TotemEntry(Row row) {
			this.row = row;
		}

		@Override
		public Component getNarration() {
			return Component.literal(row.name());
		}

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
			boolean ok = row.status() == Status.OK;
			int color = ok ? WHITE : GREY;
			int y = getContentYMiddle() - font.lineHeight / 2;
			graphics.text(font, row.name(), getContentX(), y, color);
			String right = switch (row.status()) {
				case OK -> row.distance() + " m   " + row.drumsticks() + " \uD83C\uDF57";
				case TOO_HUNGRY -> "Too hungry";
				case BLOCKED -> "Blocked";
			};
			graphics.text(font, right, getContentRight() - font.width(right), y, color);
		}

		@Override
		public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
			if (!event.isLeftMouse() || row.status() != Status.OK) return false;
			ClientPlayNetworking.send(new WarpPayload(menu.source(), row.pos()));
			onClose();
			return true;
		}
	}
}
