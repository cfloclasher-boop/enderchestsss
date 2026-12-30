package de.enderplus;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Alle 243 Slots eines Spielers (nur auf dem Server). */
public class EnderStorage {
	private final Player player;
	final NonNullList<ItemStack> items = NonNullList.withSize(EnderMenu.TOTAL, ItemStack.EMPTY);
	int unlocked = EnderMenu.FREE;

	EnderStorage(Player player) {
		this.player = player;
		EnderData data = player.getAttached(EnderData.TYPE);
		if (data != null) {
			unlocked = Math.max(EnderMenu.FREE, Math.min(EnderMenu.TOTAL, data.unlocked()));
			for (EnderData.Entry e : data.items()) {
				if (e.slot() >= 0 && e.slot() < EnderMenu.TOTAL) {
					items.set(e.slot(), e.stack().copy());
				}
			}
		}
		importVanilla();
	}

	/** Holt Items aus der normalen Enderchest herueber, damit nichts verloren geht. */
	private void importVanilla() {
		Container old = player.getEnderChestInventory();
		boolean moved = false;
		int target = 0;
		for (int i = 0; i < old.getContainerSize(); i++) {
			if (old.getItem(i).isEmpty()) {
				continue;
			}
			while (target < unlocked && !items.get(target).isEmpty()) {
				target++;
			}
			if (target >= unlocked) {
				break;
			}
			items.set(target, old.getItem(i).copy());
			old.setItem(i, ItemStack.EMPTY);
			moved = true;
		}
		if (moved) {
			save();
		}
	}

	void save() {
		List<EnderData.Entry> list = new ArrayList<>();
		for (int i = 0; i < items.size(); i++) {
			if (!items.get(i).isEmpty()) {
				list.add(new EnderData.Entry(i, items.get(i).copy()));
			}
		}
		player.setAttached(EnderData.TYPE, new EnderData(unlocked, list));
	}
}
