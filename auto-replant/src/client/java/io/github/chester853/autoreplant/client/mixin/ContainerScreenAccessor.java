package io.github.chester853.autoreplant.client.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccessor {
	@Accessor("leftPos")
	int autoReplant$leftPos();

	@Accessor("topPos")
	int autoReplant$topPos();

	@Accessor("imageWidth")
	int autoReplant$imageWidth();
}
