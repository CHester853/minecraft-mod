package io.github.chester853.warptotem.client;

import java.util.List;

import io.github.chester853.warptotem.NamePayload;
import io.github.chester853.warptotem.Route;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/** Asks for a totem's name. Escape sends nothing, so the name set at placement stays. */
public class NameScreen extends Screen {
	private static final Component ERROR = Component.literal("Name already used");

	private final BlockPos lower;
	private final String current;
	private final List<String> taken;
	private EditBox box;
	private Button done;

	public NameScreen(BlockPos lower, String current, List<String> taken) {
		super(Component.literal("Name this totem"));
		this.lower = lower;
		this.current = current;
		this.taken = taken;
	}

	@Override
	protected void init() {
		box = addRenderableWidget(new EditBox(font, width / 2 - 100, height / 2 - 20, 200, 20, title));
		box.setMaxLength(Route.MAX_NAME);
		box.setValue(current);
		box.setResponder(text -> refresh());
		done = addRenderableWidget(Button.builder(Component.literal("Done"), b -> send())
				.bounds(width / 2 - 100, height / 2 + 24, 200, 20).build());
		setInitialFocus(box);
		refresh();
	}

	private boolean clashes() {
		return Route.nameTaken(Route.cleanName(box.getValue()), taken);
	}

	private void refresh() {
		done.active = !clashes();
	}

	private void send() {
		if (clashes()) return;
		ClientPlayNetworking.send(new NamePayload(lower, box.getValue()));
		onClose();
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.isConfirmation()) {
			send();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.centeredText(font, title, width / 2, height / 2 - 40, 0xFFFFFFFF);
		if (clashes()) graphics.centeredText(font, ERROR, width / 2, height / 2 + 2, 0xFFFF5555);
	}
}
