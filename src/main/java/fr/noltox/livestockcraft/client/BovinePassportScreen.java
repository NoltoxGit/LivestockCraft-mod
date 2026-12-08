package fr.noltox.livestockcraft.client;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.entity.BovineEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * The passport of one bovine, as an open book: the bovine in 3D on the left page, following the mouse, and its
 * details on the right page. Reads the bovine's synced data each frame, so it stays up to date while open.
 */
public class BovinePassportScreen extends Screen {

	private static final ResourceLocation TEXTURE = LivestockCraft.id("textures/gui/bovine_passport.png");
	private static final int WIDTH = 256;
	private static final int HEIGHT = 180;
	/** Horizontal center of the right page in the book texture. */
	private static final int RIGHT_PAGE_CENTER_X = 189;
	/** Pixels per block of the 3D bovine. */
	private static final int ENTITY_SCALE = 35;
	private static final int TEXT_COLOR = 0x3F2A14;
	private static final int LINE_HEIGHT = 14;

	private final BovineEntity bovine;

	public BovinePassportScreen(BovineEntity bovine) {
		super(Component.translatable("item.livestockcraft.bovine_passport"));
		this.bovine = bovine;
	}

	@Override
	public void tick() {
		// The bovine died, despawned or went out of range.
		if (bovine.isRemoved()) {
			onClose();
		}
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		int left = (width - WIDTH) / 2;
		int top = (height - HEIGHT) / 2;

		// Left page: the bovine, turned towards the mouse.
		InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, left + 16, top + 20, left + 120, top + 160,
			ENTITY_SCALE, 0.0625F, mouseX, mouseY, bovine);

		// Right page: the details.
		int x = left + 140;
		int y = top + 20;
		Component title = getTitle();
		graphics.drawString(font, title, left + RIGHT_PAGE_CENTER_X - font.width(title) / 2, y, TEXT_COLOR, false);
		y += LINE_HEIGHT * 2;
		graphics.drawString(font, Component.translatable("livestockcraft.passport.breed",
			bovine.isBosTaurus() ? Component.translatable("livestockcraft.breed.bos_taurus")
				: bovine.getType().getDescription()), x, y, TEXT_COLOR, false);
		y += LINE_HEIGHT;
		int rate = bovine.getRate();
		graphics.drawString(font, Component.translatable("livestockcraft.passport.domestication",
			rate), x, y, TEXT_COLOR, false);
		y += LINE_HEIGHT;
		graphics.drawString(font, Component.translatable("livestockcraft.passport.status", Component.translatable(
			rate > 0 ? "livestockcraft.passport.status.domesticated" : "livestockcraft.passport.status.wild")),
			x, y, TEXT_COLOR, false);
		y += LINE_HEIGHT;
		graphics.drawString(font, Component.translatable("livestockcraft.passport.age", Component.translatable(
			bovine.isBaby() ? "livestockcraft.passport.age.juvenile" : "livestockcraft.passport.age.adult")),
			x, y, TEXT_COLOR, false);
	}

	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.renderBackground(graphics, mouseX, mouseY, partialTick);
		graphics.blit(TEXTURE, (width - WIDTH) / 2, (height - HEIGHT) / 2, 0, 0, WIDTH, HEIGHT);
	}

	/** The bovine keeps moving behind the open passport, like a player's model in the inventory. */
	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
