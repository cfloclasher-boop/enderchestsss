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
		this.inventoryLabelY = 183;
	}

	@Override
	protected void init() {
		super.init();
		int x = leftPos + imageWidth + 4;
		addButton("< Seite", EnderMenu.PREVIOUS, x, topPos + 18);
		addButton("Seite >", EnderMenu.NEXT, x, topPos + 40);
		addButton("+1 Slot", EnderMenu.BUY_ONE, x, topPos + 92);
		addButton("Max kaufen", EnderMenu.BUY_MAX, x, topPos + 114);
	}

	private void addButton(String label, int id, int x, int y) {
		addRenderableWidget(Button.builder(Component.literal(label),
				button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id))
				.bounds(x, y, 70, 20).build());
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractBackground(graphics, mouseX, mouseY, delta);
		graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFC6C6C6);
		for (int i = 0; i < menu.slots.size(); i++) {
			Slot slot = menu.slots.get(i);
			boolean locked = i < EnderMenu.PER_PAGE && menu.isLocked(i);
			int x = leftPos + slot.x;
			int y = topPos + slot.y;
			graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFF555555);
			graphics.fill(x, y, x + 16, y + 16, locked ? 0xFF5A2A2A : 0xFF8B8B8B);
		}
		int center = leftPos + imageWidth + 39;
		graphics.centeredText(font, "Seite " + (menu.page() + 1) + "/" + EnderMenu.PAGES, center, topPos + 68, 0xFFFFFFFF);
		graphics.centeredText(font, menu.unlocked() + "/" + EnderMenu.TOTAL + " frei", center, topPos + 140, 0xFFFFFFFF);
		graphics.centeredText(font, "1 Netherite", center, topPos + 154, 0xFFFFFFFF);
		graphics.centeredText(font, "= " + EnderMenu.SLOTS_PER_INGOT + " Slot", center, topPos + 165, 0xFFFFFFFF);
	}
}
