package de.enderplus.client;

import de.enderplus.EnderPlus;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

public class EnderPlusClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MenuScreens.register(EnderPlus.MENU, EnderScreen::new);
	}
}
