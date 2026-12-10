package fr.noltox.livestockcraft.client;

import fr.noltox.livestockcraft.entity.BovineEntity;
import fr.noltox.livestockcraft.network.ModNetworking;
import fr.noltox.livestockcraft.network.RodeoSyncPayload;
import fr.noltox.livestockcraft.rodeo.RodeoMath;
import fr.noltox.livestockcraft.rodeo.RodeoPrompt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/**
 * Client-side rodeo state: interpolates HUD values between server packets, forwards movement key presses,
 * and plays audio cues for hits, misses, and urgency.
 */
public final class RodeoClientState {

	public static final int FEEDBACK_NONE = 0;
	public static final int FEEDBACK_HIT = 1;
	public static final int FEEDBACK_MISS = 2;

	private static final long HIT_FEEDBACK_NANOS = 250_000_000L;
	private static final long MISS_FEEDBACK_NANOS = 300_000_000L;
	private static final int MOUNT_GRACE_TICKS = 15;
	private static final float URGENT_PROMPT_RATIO = 0.35F;
	private static final float CRITICAL_GRIP_RATIO = 0.25F;

	private static boolean active;
	private static int bovineId;
	private static double smoothElapsedMs;
	private static double smoothGrip = 1.0;
	private static float gripDrainPerSec;
	private static RodeoPrompt currentPrompt = RodeoPrompt.FORWARD;
	private static int promptWindowMs = 1000;
	private static double smoothPromptRemainingMs = 1000.0;
	private static int combo;
	private static int mountGraceTicks;
	private static long lastUpdateNanos;
	private static int feedbackKind = FEEDBACK_NONE;
	private static long feedbackUntilNanos;
	private static boolean urgentSoundPlayedForPrompt;
	private static int criticalTickCounter;
	private static final boolean[] PREV_KEY_DOWN = new boolean[RodeoPrompt.count()];

	private RodeoClientState() {
	}

	public static boolean isActive() {
		return active;
	}

	public static RodeoPrompt currentPrompt() {
		return currentPrompt;
	}

	public static int feedbackKind() {
		if (feedbackKind != FEEDBACK_NONE && System.nanoTime() > feedbackUntilNanos) {
			feedbackKind = FEEDBACK_NONE;
		}
		return feedbackKind;
	}

	public static int displayElapsedMs(boolean paused) {
		advance(paused);
		return Math.max(0, (int) Math.round(smoothElapsedMs));
	}

	public static float displayGrip(boolean paused) {
		advance(paused);
		return (float) Mth.clamp(smoothGrip, 0.0, 1.0);
	}

	public static float displayPromptRatio(boolean paused) {
		advance(paused);
		if (promptWindowMs <= 0) {
			return 0.0F;
		}
		return (float) Mth.clamp(smoothPromptRemainingMs / promptWindowMs, 0.0, 1.0);
	}

	/** Maps a {@link RodeoPrompt} to the player's currently configured movement {@link KeyMapping}. */
	public static KeyMapping keyMappingFor(Options options, RodeoPrompt prompt) {
		return switch (prompt) {
			case LEFT -> options.keyLeft;
			case RIGHT -> options.keyRight;
			case FORWARD -> options.keyUp;
			case BACK -> options.keyDown;
			case JUMP -> options.keyJump;
		};
	}

	/** Handles an authoritative state update or end event from the server. */
	public static void onSync(RodeoSyncPayload payload) {
		handleSync(Minecraft.getInstance(), payload);
	}

	private static void handleSync(Minecraft minecraft, RodeoSyncPayload payload) {
		byte event = payload.event();
		if (event == RodeoSyncPayload.EVENT_END_BUCKED) {
			clear();
			playUiSound(minecraft, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.85F, 0.35F);
			minecraft.getToasts().addToast(new RodeoToast(payload.elapsedMs(), payload.bestTimeMs(), payload.newRecord()));
			Component message = payload.newRecord()
				? Component.translatable("livestockcraft.rodeo.newRecord", RodeoMath.formatDuration(payload.elapsedMs()))
					.withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
				: Component.translatable("livestockcraft.rodeo.finished",
					RodeoMath.formatDuration(payload.elapsedMs()),
					RodeoMath.formatDuration(payload.bestTimeMs()))
					.withStyle(ChatFormatting.YELLOW);
			minecraft.gui.setOverlayMessage(message, false);
			return;
		}
		if (event == RodeoSyncPayload.EVENT_END_CANCELLED) {
			clear();
			minecraft.gui.setOverlayMessage(
				Component.translatable("livestockcraft.rodeo.cancelled").withStyle(ChatFormatting.GRAY), false);
			return;
		}

		boolean wasActive = active;
		if (!wasActive) {
			snapshotKeys(minecraft.options);
			mountGraceTicks = MOUNT_GRACE_TICKS;
			smoothElapsedMs = payload.elapsedMs();
			feedbackKind = FEEDBACK_NONE;
			criticalTickCounter = 0;
			urgentSoundPlayedForPrompt = false;
		} else {
			smoothElapsedMs = Math.max(smoothElapsedMs, payload.elapsedMs());
		}

		active = true;
		bovineId = payload.bovineId();
		smoothGrip = payload.grip();
		gripDrainPerSec = payload.gripDrainPerSec();
		RodeoPrompt nextPrompt = RodeoPrompt.fromId(payload.promptOrdinal());
		if (nextPrompt != null) {
			if (nextPrompt != currentPrompt || event == RodeoSyncPayload.EVENT_HIT || event == RodeoSyncPayload.EVENT_MISS) {
				urgentSoundPlayedForPrompt = false;
			}
			currentPrompt = nextPrompt;
		}
		promptWindowMs = Math.max(1, payload.promptWindowMs());
		smoothPromptRemainingMs = payload.promptRemainingMs();
		combo = payload.combo();
		lastUpdateNanos = System.nanoTime();

		if (event == RodeoSyncPayload.EVENT_HIT) {
			float pitch = Mth.clamp(0.9F + combo * 0.08F, 0.9F, 1.8F);
			playUiSound(minecraft, SoundEvents.EXPERIENCE_ORB_PICKUP, pitch, 0.45F);
			feedbackKind = FEEDBACK_HIT;
			feedbackUntilNanos = lastUpdateNanos + HIT_FEEDBACK_NANOS;
		} else if (event == RodeoSyncPayload.EVENT_MISS) {
			playUiSound(minecraft, SoundEvents.NOTE_BLOCK_BASS.value(), 0.6F, 0.50F);
			feedbackKind = FEEDBACK_MISS;
			feedbackUntilNanos = lastUpdateNanos + MISS_FEEDBACK_NANOS;
		}
	}

	/** Polls movement key edges and plays audio cues each client tick while a rodeo is active. */
	public static void onClientTick(Minecraft minecraft) {
		if (!active) {
			return;
		}
		if (minecraft.player == null || minecraft.level == null) {
			clear();
			return;
		}
		if (mountGraceTicks > 0) {
			mountGraceTicks--;
		} else if (!(minecraft.player.getVehicle() instanceof BovineEntity bovine)
			|| bovine.getId() != bovineId
			|| !bovine.isInRodeo()) {
			clear();
			return;
		}
		if (minecraft.isPaused()) {
			return;
		}

		RodeoPrompt[] prompts = RodeoPrompt.values();
		for (int i = 0; i < prompts.length; i++) {
			boolean down = keyMappingFor(minecraft.options, prompts[i]).isDown();
			if (minecraft.screen == null && down && !PREV_KEY_DOWN[i]) {
				ModNetworking.sendRodeoInput(prompts[i]);
			}
			PREV_KEY_DOWN[i] = down;
		}

		float promptRatio = displayPromptRatio(false);
		if (!urgentSoundPlayedForPrompt && promptRatio < URGENT_PROMPT_RATIO) {
			playUiSound(minecraft, SoundEvents.NOTE_BLOCK_HAT.value(), 1.5F, 0.35F);
			urgentSoundPlayedForPrompt = true;
		}
		if (displayGrip(false) < CRITICAL_GRIP_RATIO && ++criticalTickCounter % 10 == 0) {
			playUiSound(minecraft, SoundEvents.NOTE_BLOCK_HAT.value(), 0.85F, 0.30F);
		}
	}

	private static void advance(boolean paused) {
		long now = System.nanoTime();
		if (!active) {
			lastUpdateNanos = now;
			return;
		}
		double dtSec = Math.clamp((now - lastUpdateNanos) / 1_000_000_000.0, 0.0, 0.1);
		lastUpdateNanos = now;
		if (!paused) {
			smoothElapsedMs += dtSec * 1_000.0;
			smoothGrip = Math.max(0.0, smoothGrip - gripDrainPerSec * dtSec);
			smoothPromptRemainingMs = Math.max(0.0, smoothPromptRemainingMs - dtSec * 1_000.0);
		}
	}

	private static void snapshotKeys(Options options) {
		RodeoPrompt[] prompts = RodeoPrompt.values();
		for (int i = 0; i < prompts.length; i++) {
			PREV_KEY_DOWN[i] = keyMappingFor(options, prompts[i]).isDown();
		}
	}

	private static void playUiSound(Minecraft minecraft, SoundEvent sound, float pitch, float volume) {
		minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
	}

	private static void clear() {
		active = false;
		bovineId = 0;
		smoothElapsedMs = 0.0;
		smoothGrip = 1.0;
		gripDrainPerSec = 0.0F;
		combo = 0;
		mountGraceTicks = 0;
		feedbackKind = FEEDBACK_NONE;
		urgentSoundPlayedForPrompt = false;
		criticalTickCounter = 0;
	}
}
