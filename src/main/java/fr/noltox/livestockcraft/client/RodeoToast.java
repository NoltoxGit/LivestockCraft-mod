package fr.noltox.livestockcraft.client;

import fr.noltox.livestockcraft.registry.ModItems;
import fr.noltox.livestockcraft.rodeo.RodeoMath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

/**
 * Advancement-style toast displayed at the end of a rodeo ride, showing the bull rope icon, result title,
 * and final / best time.
 */
public final class RodeoToast implements Toast {

	private static final ResourceLocation BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("toast/advancement");
	private static final double DISPLAY_TIME_MS = 5_000.0;
	private static final int TITLE_COLOR_NEW_RECORD = 0xFFFFD700;
	private static final int TITLE_COLOR_FINISHED = 0xFFFFFF00;
	private static final int SUBTITLE_COLOR = 0xFFFFFFFF;

	private final Component title;
	private final Component subtitle;
	private final boolean newRecord;
	private final ItemStack icon;
	private boolean playedSound;

	public RodeoToast(int elapsedMs, int bestTimeMs, boolean newRecord) {
		this.newRecord = newRecord;
		this.icon = new ItemStack(ModItems.BULL_ROPE.get());
		String elapsed = RodeoMath.formatDuration(elapsedMs);
		String best = RodeoMath.formatDuration(bestTimeMs);
		if (newRecord) {
			this.title = Component.translatable("livestockcraft.rodeo.toast.newRecordTitle");
			this.subtitle = Component.translatable("livestockcraft.rodeo.toast.newRecordSubtitle", elapsed);
		} else {
			this.title = Component.translatable("livestockcraft.rodeo.toast.finishedTitle");
			this.subtitle = Component.translatable("livestockcraft.rodeo.toast.finishedSubtitle", elapsed, best);
		}
	}

	@Override
	public Visibility render(GuiGraphics graphics, ToastComponent toastComponent, long timeSinceLastVisible) {
		graphics.blitSprite(BACKGROUND_SPRITE, 0, 0, width(), height());
		Font font = toastComponent.getMinecraft().font;
		int titleColor = newRecord ? TITLE_COLOR_NEW_RECORD : TITLE_COLOR_FINISHED;
		graphics.drawString(font, title, 30, 7, titleColor, false);
		graphics.drawString(font, subtitle, 30, 18, SUBTITLE_COLOR, false);
		graphics.renderFakeItem(icon, 8, 8);

		if (!playedSound && timeSinceLastVisible > 0L) {
			playedSound = true;
			if (newRecord) {
				toastComponent.getMinecraft().getSoundManager().play(
					SimpleSoundInstance.forUI(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F));
			}
		}

		return timeSinceLastVisible >= DISPLAY_TIME_MS * toastComponent.getNotificationDisplayTimeMultiplier()
			? Visibility.HIDE
			: Visibility.SHOW;
	}
}
