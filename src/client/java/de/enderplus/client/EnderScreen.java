package de.enderplus.client;

import de.enderplus.EnderMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class EnderScreen extends AbstractContainerScreen<EnderMenu> {
	public EnderScreen(EnderMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 277);
		// Standard-Beschriftung ausblenden, wir zeichnen sie selbst in hell
		this.titleLabelY = -10000;
		this.inventoryLabelY = -10000;
	}

	@Override
	protected void init() {
		super.init();
		addArrow("<", EnderMenu.PREVIOUS, leftPos + 7);
		addArrow(">", EnderMenu.NEXT, leftPos + imageWidth - 21);
	}

	private void addArrow(String label, int id, int x) {
		addRenderableWidget(Button.builder(Component.literal(label),
				button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id))
				.bounds(x, topPos + 3, 14, 13).build());
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractBackground(graphics, mouseX, mouseY, delta);
		graphics.fill(leftPos - 1, topPos - 1, leftPos + imageWidth + 1, topPos + imageHeight + 1, 0xFF000000);
		graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF1E1E24);
		for (Slot slot : menu.slots) {
			int x = leftPos + slot.x;
			int y = topPos + slot.y;
			graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFF0E0E12);
			graphics.fill(x, y, x + 16, y + 16, 0xFF34343C);
		}
		int center = leftPos + imageWidth / 2;
		graphics.centeredText(font, "Enderchest " + (menu.page() + 1) + "/" + EnderMenu.PAGES, center, topPos + 6, 0xFFFFFFFF);
		graphics.centeredText(font, "Inventar", center, topPos + 183, 0xFFBBBBBB);
	}
}
