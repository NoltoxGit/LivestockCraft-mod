package fr.noltox.livestockcraft.menu;

import fr.noltox.livestockcraft.accessory.AccessorySlot;
import fr.noltox.livestockcraft.accessory.BovineAccessories;
import fr.noltox.livestockcraft.entity.bovine.BovineEntity;
import fr.noltox.livestockcraft.registry.ModMenus;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Container menu for a tamed adult bovine's 2 cosmetic accessory slots (head and body) and the player inventory.
 */
public class BovineInventoryMenu extends AbstractContainerMenu {

	private static final int PLAYER_INV_ROWS = 3;
	private static final int PLAYER_INV_COLS = 9;
	private static final int PLAYER_INV_START = AccessorySlot.COUNT;
	private static final int PLAYER_INV_END = PLAYER_INV_START + PLAYER_INV_ROWS * PLAYER_INV_COLS;
	private static final int PLAYER_HOTBAR_END = PLAYER_INV_END + PLAYER_INV_COLS;
	private static final double INTERACT_RANGE = 4.0;

	private final Container accessories;
	@Nullable
	private final BovineEntity bovine;

	/** Client-side factory invoked when the server opens this menu with the bovine's entity id. */
	public static BovineInventoryMenu fromNetwork(int syncId, Inventory playerInventory, int entityId) {
		Entity entity = playerInventory.player.level().getEntity(entityId);
		BovineEntity bovine = entity instanceof BovineEntity b ? b : null;
		return new BovineInventoryMenu(syncId, playerInventory, new SimpleContainer(AccessorySlot.COUNT), bovine);
	}

	// Minecraft menus register their slots in the constructor through AbstractContainerMenu.addSlot.
	@SuppressWarnings("PMD.ConstructorCallsOverridableMethod")
	public BovineInventoryMenu(int syncId, Inventory playerInventory, Container accessories, @Nullable BovineEntity bovine) {
		super(ModMenus.BOVINE_INVENTORY.get(), syncId);
		checkContainerSize(accessories, AccessorySlot.COUNT);
		this.accessories = accessories;
		this.bovine = bovine;
		accessories.startOpen(playerInventory.player);

		for (AccessorySlot slot : AccessorySlot.VALUES) {
			addSlot(new Slot(accessories, slot.index(), 8, 18 + slot.index() * 18) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return BovineAccessories.accepts(slot, stack);
				}

				@Override
				public int getMaxStackSize() {
					return 1;
				}

				@Override
				public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
					super.setByPlayer(newStack, oldStack);
					if (!newStack.isEmpty() && !ItemStack.matches(newStack, oldStack)
						&& bovine != null && playerInventory.player instanceof ServerPlayer player) {
						bovine.playSound(SoundEvents.LLAMA_SWAG.value(), 1.0F, 1.0F);
						CriteriaTriggers.PLAYER_INTERACTED_WITH_ENTITY.trigger(player, newStack, bovine);
					}
				}
			});
		}

		for (int row = 0; row < PLAYER_INV_ROWS; row++) {
			for (int col = 0; col < PLAYER_INV_COLS; col++) {
				addSlot(new Slot(playerInventory, col + row * PLAYER_INV_COLS + PLAYER_INV_COLS,
					8 + col * 18, 84 + row * 18));
			}
		}

		for (int col = 0; col < PLAYER_INV_COLS; col++) {
			addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
		}
	}

	@Nullable
	public BovineEntity getBovine() {
		return bovine;
	}

	@Override
	public boolean stillValid(Player player) {
		return bovine != null
			&& bovine.isAlive()
			&& bovine.canWearAccessories()
			&& accessories.stillValid(player)
			&& player.canInteractWithEntity(bovine, INTERACT_RANGE);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = slots.get(index);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();

		if (index < AccessorySlot.COUNT) {
			if (!moveItemStackTo(stack, PLAYER_INV_START, PLAYER_HOTBAR_END, true)) {
				return ItemStack.EMPTY;
			}
		} else {
			Optional<AccessorySlot> target = BovineAccessories.slotFor(stack);
			if (target.isPresent() && !getSlot(target.get().index()).hasItem()) {
				int targetIndex = target.get().index();
				if (!moveItemStackTo(stack, targetIndex, targetIndex + 1, false)) {
					return ItemStack.EMPTY;
				}
			} else if (index < PLAYER_INV_END) {
				if (!moveItemStackTo(stack, PLAYER_INV_END, PLAYER_HOTBAR_END, false)) {
					return ItemStack.EMPTY;
				}
			} else if (index < PLAYER_HOTBAR_END) {
				if (!moveItemStackTo(stack, PLAYER_INV_START, PLAYER_INV_END, false)) {
					return ItemStack.EMPTY;
				}
			}
		}

		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		if (stack.getCount() == original.getCount()) {
			return ItemStack.EMPTY;
		}
		slot.onTake(player, stack);
		return original;
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		accessories.stopOpen(player);
	}
}
