package fr.noltox.livestockcraft.client;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.domestication.bovine.BovineDomestication;
import fr.noltox.livestockcraft.domestication.Climate;
import fr.noltox.livestockcraft.domestication.bovine.Family;
import fr.noltox.livestockcraft.entity.DomesticAnimal;
import fr.noltox.livestockcraft.entity.bovine.BovineEntity;
import fr.noltox.livestockcraft.entity.chicken.ChickenEntity;
import fr.noltox.livestockcraft.rodeo.RodeoMath;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

/**
 * The passport of one animal, as an open book: the animal in 3D on the left page, following the mouse, and its
 * details on the right page. Reads the animal's synced data each frame, so it stays up to date while open.
 */
public class PassportScreen extends Screen {

	private static final ResourceLocation TEXTURE = LivestockCraft.id("textures/gui/bovine/bovine_passport.png");
	private static final int WIDTH = 256;
	private static final int HEIGHT = 180;
	/** Horizontal center of the title area to the left of the CERFE badge on the right page. */
	private static final int TITLE_CENTER_X = 174;
	/** Maximum width of the title area before the CERFE badge ({@code x = 217}). */
	private static final int TITLE_MAX_WIDTH = 84;
	/** Vertical band between the top punch holes ({@code y = 17}) and the first box border ({@code y = 41}). */
	private static final int TITLE_AREA_TOP = 18;
	private static final int TITLE_AREA_HEIGHT = 23;
	private static final int TITLE_LINE_HEIGHT = 10;
	/** Left margin, top margin and maximum line width of detail rows inside the right-page boxes ({@code x = 130..246}). */
	private static final int DETAIL_X = 134;
	private static final int DETAIL_START_Y = 48;
	private static final int DETAIL_BOTTOM = 155;
	/** Maximum line width on the right page before wrapping to the next ruled line. */
	private static final int RIGHT_PAGE_WIDTH = 108;
	/** Pixels per block of the 3D animal. */
	private static final int BOVINE_SCALE = 35;
	private static final int CHICKEN_SCALE = 70;
	private static final int TEXT_COLOR = 0x3F2A14;
	private static final int LINE_HEIGHT = 14;
	private static final Component STATUS_DOMESTICATED = Component.translatable("livestockcraft.passport.status.domesticated");
	private static final Component STATUS_WILD = Component.translatable("livestockcraft.passport.status.wild");
	private static final Component AGE_JUVENILE = Component.translatable("livestockcraft.passport.age.juvenile");
	private static final Component AGE_ADULT = Component.translatable("livestockcraft.passport.age.adult");
	private static final Component MIXED_LINE = Component.translatable("livestockcraft.passport.line.mixed");
	private static final Component DAIRY_LINE = Component.translatable("livestockcraft.passport.line.dairy");
	private static final Component BEEF_LINE = Component.translatable("livestockcraft.passport.line.beef");
	private static final Component RODEO_RECORD_NONE = Component.translatable("livestockcraft.passport.rodeoRecord.none");

	private static final Component SEX_HEN = Component.translatable("livestockcraft.passport.sex.hen");
	private static final Component SEX_ROOSTER = Component.translatable("livestockcraft.passport.sex.rooster");

	private final DomesticAnimal animal;

	public PassportScreen(DomesticAnimal animal) {
		super(Component.translatable("item.livestockcraft.cattle_passport"));
		this.animal = animal;
	}

	@Override
	public void tick() {
		// The animal died, despawned or went out of range.
		if (animal.isRemoved()) {
			onClose();
		}
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		int left = (width - WIDTH) / 2;
		int top = (height - HEIGHT) / 2;

		// Left page: the animal, turned towards the mouse.
		InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, left + 16, top + 20, left + 120, top + 160,
			animal instanceof ChickenEntity ? CHICKEN_SCALE : BOVINE_SCALE, 0.0625F, mouseX, mouseY, animal);

		// Right page: header title (left of the CERFE badge) and details.
		drawTitle(graphics, left, top);
		int x = left + DETAIL_X;
		int y = top + DETAIL_START_Y;
		y = drawWrappedLine(graphics, Component.translatable("livestockcraft.passport.breed", animal.getBreedName()), x, y);
		if (animal instanceof BovineEntity bovine) {
			y = drawWrappedLine(graphics, lineage(bovine), x, y);
		} else if (animal instanceof ChickenEntity chicken) {
			y = drawWrappedLine(graphics, chicken.isRooster() ? SEX_ROOSTER : SEX_HEN, x, y);
		}
		y = drawWrappedLine(graphics, Component.translatable("livestockcraft.passport.domestication", animal.getRate()), x, y);
		y = drawWrappedLine(graphics, Component.translatable("livestockcraft.passport.status",
			animal.isTamed() ? STATUS_DOMESTICATED : STATUS_WILD), x, y);
		y = drawWrappedLine(graphics, Component.translatable("livestockcraft.passport.age", animal.isBaby() ? AGE_JUVENILE : AGE_ADULT), x, y);
		if (animal instanceof BovineEntity bovine) {
			drawRodeoRecord(graphics, bovine, x, y);
		}
	}

	private static Component lineage(BovineEntity bovine) {
		if (bovine.isTamed() && bovine.getStage() >= BovineDomestication.BOS_TAURUS_STAGE) {
			if (bovine.getFamily().orElse(null) == Family.BEEF) {
				return BEEF_LINE;
			}
			if (bovine.getClimate() != Climate.COLD) {
				return DAIRY_LINE;
			}
		}
		return MIXED_LINE;
	}

	private void drawRodeoRecord(GuiGraphics graphics, BovineEntity bovine, int x, int y) {
		int bestRodeoMs = bovine.getBestRodeoTimeMs();
		if ((bovine.isTamed() && !bovine.isBaby()) || bestRodeoMs > 0) {
			String recordHolder = bovine.getBestRodeoPlayer();
			Component line = bestRodeoMs > 0 && isMultiplayer() && !recordHolder.isEmpty()
				? Component.translatable("livestockcraft.passport.rodeoRecordBy",
					RodeoMath.formatDuration(bestRodeoMs), recordHolder)
				: Component.translatable("livestockcraft.passport.rodeoRecord", bestRodeoMs > 0
					? Component.literal(RodeoMath.formatDuration(bestRodeoMs))
					: RODEO_RECORD_NONE);
			drawWrappedLine(graphics, line, x, y);
		}
	}

	private boolean isMultiplayer() {
		return minecraft != null && !minecraft.isSingleplayer();
	}

	private void drawTitle(GuiGraphics graphics, int left, int top) {
		List<FormattedCharSequence> lines = font.split(getTitle(), TITLE_MAX_WIDTH);
		int totalHeight = lines.isEmpty() ? 0 : (lines.size() - 1) * TITLE_LINE_HEIGHT + font.lineHeight;
		int titleY = top + TITLE_AREA_TOP + Math.max(0, (TITLE_AREA_HEIGHT - totalHeight) / 2);
		for (FormattedCharSequence line : lines) {
			graphics.drawString(font, line, left + TITLE_CENTER_X - font.width(line) / 2, titleY, TEXT_COLOR, false);
			titleY += TITLE_LINE_HEIGHT;
		}
	}

	private int drawWrappedLine(GuiGraphics graphics, Component text, int x, int y) {
		List<FormattedCharSequence> lines = font.split(text, RIGHT_PAGE_WIDTH);
		int continuations = lines.size() - 1;
		boolean compact = continuations >= 2;
		int lineHeight = compact ? font.lineHeight : LINE_HEIGHT;
		int bottom = (height - HEIGHT) / 2 + DETAIL_BOTTOM;
		if (compact && y + continuations * lineHeight + font.lineHeight > bottom) {
			lineHeight--;
		}
		int textY = Math.min(y, bottom - continuations * lineHeight - font.lineHeight);
		for (FormattedCharSequence line : lines) {
			graphics.drawString(font, line, x, textY, TEXT_COLOR, false);
			textY += lineHeight;
		}
		return y + lines.size() * lineHeight;
	}

	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.renderBackground(graphics, mouseX, mouseY, partialTick);
		graphics.blit(TEXTURE, (width - WIDTH) / 2, (height - HEIGHT) / 2, 0, 0, WIDTH, HEIGHT);
	}

	/** The animal keeps moving behind the open passport, like a player's model in the inventory. */
	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
