package io.github.chester853.inventorysort.client.mixin;

import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccessor {
	@Accessor("leftPos")
	int inventorySort$leftPos();

	@Accessor("topPos")
	int inventorySort$topPos();

	@Accessor("imageWidth")
	int inventorySort$imageWidth();

	@Accessor("titleLabelY")
	int inventorySort$titleLabelY();

	@Accessor("inventoryLabelY")
	int inventorySort$inventoryLabelY();

	@Invoker("getHoveredSlot")
	SlotWidget inventorySort$hoveredSlot();
}
