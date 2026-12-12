package fr.noltox.livestockcraft.client;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.accessory.AccessorySlot;
import fr.noltox.livestockcraft.entity.BovineEntity;
import fr.noltox.livestockcraft.menu.BovineInventoryMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * Container screen for a tamed adult bovine's 2 cosmetic accessory slots (head and body).
 */
public class BovineInventoryScreen extends AbstractContainerScreen<BovineInventoryMenu> {

	private static final ResourceLocation TEXTURE = LivestockCraft.id("textures/gui/bovine/bovine_inventory.png");
	private static final int ENTITY_SCALE = 20;
	private static final int SLOT_ICON_U = 176;
	private static final int SLOT_ICON_SIZE = 16;

	private float xMouse;
	private float yMouse;

	public BovineInventoryScreen(BovineInventoryMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
		this.imageWidth = 176;
		this.imageHeight = 166;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		this.xMouse = mouseX;
		this.yMouse = mouseY;
		super.render(graphics, mouseX, mouseY, partialTick);
		this.renderTooltip(graphics, mouseX, mouseY);
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		int left = leftPos;
		int top = topPos;
		graphics.blit(TEXTURE, left, top, 0, 0, imageWidth, imageHeight);

		for (AccessorySlot slot : AccessorySlot.VALUES) {
			if (!menu.getSlot(slot.index()).hasItem()) {
				graphics.blit(TEXTURE, left + 8, top + 18 + slot.index() * 18,
					SLOT_ICON_U, slot.index() * SLOT_ICON_SIZE, SLOT_ICON_SIZE, SLOT_ICON_SIZE);
			}
		}

		BovineEntity bovine = menu.getBovine();
		if (bovine != null) {
			InventoryScreen.renderEntityInInventoryFollowsMouse(graphics,
				left + 30, top + 18, left + 168, top + 70,
				ENTITY_SCALE, 0.0625F, xMouse, yMouse, bovine);
		}
	}

	@Override
	protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
		super.renderTooltip(graphics, mouseX, mouseY);
		if (hoveredSlot != null && !hoveredSlot.hasItem() && hoveredSlot.index < AccessorySlot.COUNT) {
			graphics.renderTooltip(font,
				Component.translatable(AccessorySlot.VALUES.get(hoveredSlot.index).translationKey()),
				mouseX, mouseY);
		}
	}
}
