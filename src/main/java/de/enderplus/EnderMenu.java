package de.enderplus;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class EnderMenu extends AbstractContainerMenu {
	// Hier kannst du Preis und Gratis-Slots aendern
	public static final int FREE = 243; // alle Slots gratis
	public static final int SLOTS_PER_INGOT = 1;

	public static final int PER_PAGE = 81;
	public static final int PAGES = 3;
	public static final int TOTAL = PER_PAGE * PAGES;

	public static final int PREVIOUS = 0;
	public static final int NEXT = 1;
	public static final int BUY_ONE = 2;
	public static final int BUY_MAX = 3;

	private final DataSlot page = DataSlot.standalone();
	private final DataSlot unlocked = DataSlot.standalone();
	private final EnderStorage storage; // null auf dem Client
	private final BlockPos pos;

	/** Client */
	public EnderMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, null, null);
	}

	EnderMenu(int containerId, Inventory inventory, EnderStorage storage, BlockPos pos) {
		super(EnderPlus.MENU, containerId);
		this.storage = storage;
		this.pos = pos;
		unlocked.set(storage == null ? FREE : storage.unlocked);

		Container view = storage == null ? new SimpleContainer(PER_PAGE) : new PageView();
		for (int i = 0; i < PER_PAGE; i++) {
			addSlot(new PageSlot(view, i, 8 + i % 9 * 18, 18 + i / 9 * 18));
		}
		addStandardInventorySlots(inventory, 8, 194);
		addDataSlot(page);
		addDataSlot(unlocked);
	}

	public int page() {
		return page.get();
	}

	public int unlocked() {
		return unlocked.get();
	}

	public boolean isLocked(int slotOnPage) {
		return page() * PER_PAGE + slotOnPage >= unlocked();
	}

	@Override
	public boolean clickMenuButton(Player player, int id) {
		if (storage == null) {
			return false;
		}
		if (id == PREVIOUS && page() > 0) {
			page.set(page() - 1);
		} else if (id == NEXT && page() < PAGES - 1) {
			page.set(page() + 1);
		} else if (id == BUY_ONE) {
			buy(player, 1);
		} else if (id == BUY_MAX) {
			buy(player, TOTAL);
		} else {
			return false;
		}
		broadcastChanges();
		return true;
	}

	private void buy(Player player, int maxIngots) {
		Inventory inventory = player.getInventory();
		int paid = 0;
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			while (paid < maxIngots && storage.unlocked < TOTAL && stack.is(Items.NETHERITE_INGOT)) {
				stack.shrink(1);
				storage.unlocked = Math.min(TOTAL, storage.unlocked + SLOTS_PER_INGOT);
				paid++;
			}
		}
		if (paid > 0) {
			inventory.setChanged();
			unlocked.set(storage.unlocked);
			storage.save();
		}
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = slots.get(index);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();
		boolean fromChest = index < PER_PAGE;
		if (!moveItemStackTo(stack, fromChest ? PER_PAGE : 0, fromChest ? slots.size() : PER_PAGE, fromChest)) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return original;
	}

	@Override
	public boolean stillValid(Player player) {
		return pos == null || (player.level().getBlockState(pos).is(Blocks.ENDER_CHEST)
				&& player.isWithinBlockInteractionRange(pos, 4.0));
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		if (storage != null) {
			storage.save();
		}
	}

	private class PageSlot extends Slot {
		PageSlot(Container container, int index, int x, int y) {
			super(container, index, x, y);
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return !isLocked(getContainerSlot());
		}
	}

	/** Zeigt die 81 Slots der aktuellen Seite. */
	private class PageView implements Container {
		private int real(int slot) {
			return page() * PER_PAGE + slot;
		}

		@Override
		public int getContainerSize() {
			return PER_PAGE;
		}

		@Override
		public boolean isEmpty() {
			return storage.items.stream().allMatch(ItemStack::isEmpty);
		}

		@Override
		public ItemStack getItem(int slot) {
			return storage.items.get(real(slot));
		}

		@Override
		public ItemStack removeItem(int slot, int count) {
			ItemStack result = ContainerHelper.removeItem(storage.items, real(slot), count);
			if (!result.isEmpty()) {
				setChanged();
			}
			return result;
		}

		@Override
		public ItemStack removeItemNoUpdate(int slot) {
			return ContainerHelper.takeItem(storage.items, real(slot));
		}

		@Override
		public void setItem(int slot, ItemStack stack) {
			storage.items.set(real(slot), stack);
			setChanged();
		}

		@Override
		public void setChanged() {
			storage.save();
		}

		@Override
		public boolean stillValid(Player player) {
			return true;
		}

		@Override
		public void clearContent() {
			for (int i = 0; i < PER_PAGE; i++) {
				storage.items.set(real(i), ItemStack.EMPTY);
			}
			setChanged();
		}
	}
}
