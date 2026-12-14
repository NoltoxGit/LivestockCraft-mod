package fr.noltox.livestockcraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import fr.noltox.livestockcraft.network.ModNetworking;
import fr.noltox.livestockcraft.rodeo.RodeoPrompt;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

//? if neoforge {
/*import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
*///?}

/** The independently configurable controls used by the rodeo HUD and input handler. */
public final class RodeoKeyMappings {

	public static final String CATEGORY = "key.categories.livestockcraft";
	//? if neoforge {
	/*private static final IKeyConflictContext RODEO_CONTEXT = new IKeyConflictContext() {
		@Override
		public boolean isActive() {
			return acceptsInput();
		}

		@Override
		public boolean conflicts(IKeyConflictContext other) {
			// NeoForge uses IN_GAME here to allow plain keys while a modifier is held.
			return equals(other) || other == KeyConflictContext.IN_GAME;
		}
	};
	*///?}

	private static final Map<RodeoPrompt, KeyMapping> MAPPINGS = Map.of(
		RodeoPrompt.LEFT, create("left", InputConstants.KEY_D),
		RodeoPrompt.RIGHT, create("right", InputConstants.KEY_F),
		RodeoPrompt.FORWARD, create("forward", InputConstants.KEY_J),
		RodeoPrompt.BACK, create("back", InputConstants.KEY_K),
		RodeoPrompt.JUMP, create("jump", InputConstants.KEY_SPACE)
	);

	private RodeoKeyMappings() {
	}

	public static void register(Consumer<KeyMapping> registrar) {
		MAPPINGS.values().forEach(registrar);
	}

	public static KeyMapping forPrompt(RodeoPrompt prompt) {
		return Objects.requireNonNull(MAPPINGS.get(prompt));
	}

	/** Tracks press edges and returns whether the active rodeo consumes this input. */
	public static boolean onKeyState(InputConstants.Key input, boolean down) {
		@Nullable RodeoPrompt pressed = null;
		boolean rodeoInput = false;
		for (Map.Entry<RodeoPrompt, KeyMapping> entry : MAPPINGS.entrySet()) {
			KeyMapping binding = entry.getValue();
			if (!binding.saveString().equals(input.getName())) {
				continue;
			}
			if (down && matches(binding, input)) {
				rodeoInput = true;
				if (!binding.isDown() && (pressed == null || entry.getKey() == RodeoClientState.currentPrompt())) {
					pressed = entry.getKey();
				}
			}
			binding.setDown(down);
		}
		if (!rodeoInput || !acceptsInput()) {
			return false;
		}
		if (pressed != null) {
			ModNetworking.sendRodeoInput(pressed);
		}
		return true;
	}

	public static boolean consumesClick(InputConstants.Key input) {
		return acceptsInput() && MAPPINGS.values().stream().anyMatch(binding -> matches(binding, input));
	}

	private static boolean acceptsInput() {
		if (!RodeoClientState.isActive()) {
			return false;
		}
		Minecraft minecraft = Minecraft.getInstance();
		return minecraft.player != null && minecraft.level != null && minecraft.screen == null && !minecraft.isPaused();
	}

	private static boolean matches(KeyMapping binding, InputConstants.Key input) {
		//? if neoforge {
		/*return binding.isActiveAndMatches(input);
		*///?} else {
		return binding.saveString().equals(input.getName());
		//?}
	}

	private static KeyMapping create(String action, int key) {
		//? if neoforge {
		/*return new KeyMapping("key.livestockcraft.rodeo." + action, RODEO_CONTEXT, InputConstants.Type.KEYSYM, key, CATEGORY);
		*///?} else {
		return new KeyMapping("key.livestockcraft.rodeo." + action, key, CATEGORY);
		//?}
	}
}
