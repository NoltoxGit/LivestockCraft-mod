package fr.noltox.livestockcraft.client;

import com.mojang.blaze3d.systems.RenderSystem;
import fr.noltox.livestockcraft.rodeo.RodeoMath;
import fr.noltox.livestockcraft.rodeo.RodeoPrompt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

/**
 * Renders the hybrid rodeo HUD: replaces the vanilla XP bar slot with the grip gauge and slim QTE timer bar
 * (in both Survival and Creative), and updates the vanilla action bar with the live millisecond timer and key prompt.
 */
public final class RodeoHud {

	private static final ResourceLocation EXPERIENCE_BAR_BG = ResourceLocation.withDefaultNamespace("hud/experience_bar_background");
	private static final ResourceLocation EXPERIENCE_BAR_FILL = ResourceLocation.withDefaultNamespace("hud/experience_bar_progress");
	private static final ResourceLocation JUMP_BAR_FILL = ResourceLocation.withDefaultNamespace("hud/jump_bar_progress");
	private static final ResourceLocation JUMP_BAR_COOLDOWN = ResourceLocation.withDefaultNamespace("hud/jump_bar_cooldown");

	private static final int BAR_WIDTH = 182;
	private static final int BAR_HEIGHT = 5;
	private static final int PROMPT_BAR_HEIGHT = 2;

	private RodeoHud() {
	}

	public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
		if (!RodeoClientState.isActive()) {
			return;
		}
		renderFor(Minecraft.getInstance(), graphics);
	}

	private static void renderFor(Minecraft minecraft, GuiGraphics graphics) {
		if (minecraft.player == null || minecraft.options.hideGui) {
			return;
		}

		boolean paused = minecraft.isPaused();
		int elapsedMs = RodeoClientState.displayElapsedMs(paused);
		float grip = RodeoClientState.displayGrip(paused);
		float promptRatio = RodeoClientState.displayPromptRatio(paused);
		RodeoPrompt prompt = RodeoClientState.currentPrompt();

		updateActionBar(minecraft, elapsedMs, prompt, promptRatio);
		renderGripBar(graphics, grip, promptRatio);
	}

	private static void updateActionBar(Minecraft minecraft, int elapsedMs, RodeoPrompt prompt, float promptRatio) {
		Component keyName = RodeoClientState.keyMappingFor(minecraft.options, prompt).getTranslatedKeyMessage();
		int feedback = RodeoClientState.feedbackKind();

		ChatFormatting timerColor = feedback == RodeoClientState.FEEDBACK_HIT
			? ChatFormatting.GREEN
			: feedback == RodeoClientState.FEEDBACK_MISS ? ChatFormatting.RED : ChatFormatting.GOLD;
		ChatFormatting promptColor = promptRatio < 0.35F ? ChatFormatting.RED : ChatFormatting.AQUA;

		MutableComponent timerPart = Component.literal(RodeoMath.formatDuration(elapsedMs))
			.withStyle(timerColor, ChatFormatting.BOLD);
		MutableComponent keyPart = Component.literal("[")
			.append(keyName)
			.append("] " + prompt.symbol())
			.withStyle(promptColor, ChatFormatting.BOLD);

		MutableComponent message = timerPart.append(Component.literal("  •  ").withStyle(ChatFormatting.DARK_GRAY)).append(keyPart);
		minecraft.gui.setOverlayMessage(message, false);
	}

	private static void renderGripBar(GuiGraphics graphics, float grip, float promptRatio) {
		int x = graphics.guiWidth() / 2 - BAR_WIDTH / 2;
		int y = graphics.guiHeight() - 32 + 3;

		RenderSystem.enableBlend();
		// Slim QTE prompt countdown bar directly above the grip gauge.
		int promptY = y - PROMPT_BAR_HEIGHT - 1;
		graphics.fill(x, promptY, x + BAR_WIDTH, promptY + PROMPT_BAR_HEIGHT, 0x80000000);
		int promptWidth = Math.round(promptRatio * BAR_WIDTH);
		if (promptWidth > 0) {
			int promptFillColor = promptRatio < 0.35F ? 0xFFFF4444 : promptRatio < 0.65F ? 0xFFFFAA00 : 0xFF55FFFF;
			graphics.fill(x, promptY, x + promptWidth, promptY + PROMPT_BAR_HEIGHT, promptFillColor);
		}

		// Main grip gauge in the vanilla XP bar slot.
		graphics.blitSprite(EXPERIENCE_BAR_BG, x, y, BAR_WIDTH, BAR_HEIGHT);
		int fillWidth = Math.round(grip * BAR_WIDTH);
		if (fillWidth > 0) {
			ResourceLocation fillSprite = grip >= 0.55F
				? EXPERIENCE_BAR_FILL
				: grip >= 0.25F ? JUMP_BAR_FILL : JUMP_BAR_COOLDOWN;
			graphics.blitSprite(fillSprite, BAR_WIDTH, BAR_HEIGHT, 0, 0, x, y, fillWidth, BAR_HEIGHT);
		}
		RenderSystem.disableBlend();
	}
}
