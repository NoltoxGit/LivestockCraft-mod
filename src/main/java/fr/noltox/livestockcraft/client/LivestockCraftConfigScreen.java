package fr.noltox.livestockcraft.client;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.config.ConfigFile;
import fr.noltox.livestockcraft.config.LivestockCraftConfig;
import fr.noltox.livestockcraft.domestication.DomesticationConfig;
import fr.noltox.livestockcraft.rodeo.RodeoConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * In-game editor for {@code livestockcraft.toml}, opened from Mod Menu (Fabric) or the Mods screen (NeoForge).
 * It edits the file only: like a manual edit, changes apply after a restart.
 */
public class LivestockCraftConfigScreen extends Screen {

	private static final int ROW_HEIGHT = 24;
	private static final int FIELD_WIDTH = 150;
	private static final int VALID_COLOR = 0xE0E0E0;
	private static final int INVALID_COLOR = 0xFF5555;

	private final Screen parent;
	private final List<Row> rows = new ArrayList<>();
	private EditBox steps;
	private EditBox cooldown;
	private EditBox multiplier;
	private CycleButton<Boolean> reduceCows;
	private CycleButton<Boolean> rodeoEnabled;
	private EditBox rodeoDifficulty;
	private Button doneButton;

	/** A label on the left and its widget on the right. */
	private record Row(Component label, int y) {
	}

	public LivestockCraftConfigScreen(Screen parent) {
		super(Component.translatable("livestockcraft.config.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		rows.clear();
		// Show what is in the file now, which may differ from the values loaded at startup.
		LivestockCraftConfig config = readFile();
		int x = width / 2 + 5;
		int y = 40;

		steps = addField("stepsGainedPerBirth", x, y, String.valueOf(config.domestication().stepsGainedPerBirth()),
			value -> validInt(value, DomesticationConfig.MAX_STEPS_GAINED_PER_BIRTH));
		cooldown = addField("cooldownSeconds", x, y += ROW_HEIGHT, String.valueOf(config.milkCooldownSeconds()),
			value -> validInt(value, LivestockCraftConfig.MAX_MILK_COOLDOWN_SECONDS));
		multiplier = addField("bovineSpawnWeightMultiplier", x, y += ROW_HEIGHT, String.valueOf(config.bovineSpawnWeightMultiplier()),
			LivestockCraftConfigScreen::validMultiplier);

		y += ROW_HEIGHT;
		rows.add(new Row(Component.translatable("livestockcraft.config.reduceVanillaCowWeight"), y));
		reduceCows = addRenderableWidget(CycleButton.onOffBuilder(config.reduceVanillaCowWeight())
			.displayOnlyValue()
			.withTooltip(value -> Tooltip.create(Component.translatable("livestockcraft.config.reduceVanillaCowWeight.tooltip")))
			.create(x, y, FIELD_WIDTH, 20, Component.translatable("livestockcraft.config.reduceVanillaCowWeight")));

		y += ROW_HEIGHT;
		rows.add(new Row(Component.translatable("livestockcraft.config.rodeoEnabled"), y));
		rodeoEnabled = addRenderableWidget(CycleButton.onOffBuilder(config.rodeo().enabled())
			.displayOnlyValue()
			.withTooltip(value -> Tooltip.create(Component.translatable("livestockcraft.config.rodeoEnabled.tooltip")))
			.create(x, y, FIELD_WIDTH, 20, Component.translatable("livestockcraft.config.rodeoEnabled")));

		rodeoDifficulty = addField("rodeoDifficultyMultiplier", x, y + ROW_HEIGHT,
			String.valueOf(config.rodeo().difficultyMultiplier()),
			value -> validDouble(value, RodeoConfig.MIN_DIFFICULTY, RodeoConfig.MAX_DIFFICULTY));

		doneButton = addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> saveAndClose())
			.bounds(width / 2 - 155, height - 28, FIELD_WIDTH, 20).build());
		addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
			.bounds(width / 2 + 5, height - 28, FIELD_WIDTH, 20).build());
		updateValidity();
	}

	/** Adds a labelled text field; its text turns red and blocks saving while {@code valid} rejects it. */
	private EditBox addField(String key, int x, int y, String value, Predicate<String> valid) {
		Component label = Component.translatable("livestockcraft.config." + key);
		rows.add(new Row(label, y));
		EditBox box = addRenderableWidget(new EditBox(font, x, y, FIELD_WIDTH, 20, label));
		box.setMaxLength(64);
		box.setValue(value);
		box.setTooltip(Tooltip.create(Component.translatable("livestockcraft.config." + key + ".tooltip")));
		box.setResponder(text -> {
			box.setTextColor(valid.test(text) ? VALID_COLOR : INVALID_COLOR);
			updateValidity();
		});
		box.setTextColor(valid.test(value) ? VALID_COLOR : INVALID_COLOR);
		return box;
	}

	private void updateValidity() {
		if (doneButton != null) {
			doneButton.active = parse() != null;
		}
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(font, title, width / 2, 15, 0xFFFFFF);
		for (Row row : rows) {
			graphics.drawString(font, row.label(), width / 2 - 155, row.y() + 6, 0xFFFFFF);
		}
		graphics.drawCenteredString(font, Component.translatable("livestockcraft.config.restart"), width / 2, height - 44, 0xA0A0A0);
	}

	private void saveAndClose() {
		LivestockCraftConfig config = parse();
		if (config == null) {
			return;
		}
		try {
			ConfigFile.save(configDir(), config);
		} catch (IOException e) {
			LivestockCraft.LOGGER.error("Could not save {}", ConfigFile.FILE_NAME, e);
		}
		onClose();
	}

	@Override
	public void onClose() {
		// Only null before init(), when the screen was never opened.
		if (minecraft != null) {
			minecraft.setScreen(parent);
		}
	}

	/** The config built from the fields, or {@code null} if a field is invalid. Ranges are checked by the records. */
	private @Nullable LivestockCraftConfig parse() {
		try {
			return new LivestockCraftConfig(
				new DomesticationConfig(Integer.parseInt(steps.getValue().strip())),
				new RodeoConfig(rodeoEnabled.getValue(), Double.parseDouble(rodeoDifficulty.getValue().strip())),
				Integer.parseInt(cooldown.getValue().strip()),
				Double.parseDouble(multiplier.getValue().strip()),
				reduceCows.getValue()
			);
		} catch (IllegalArgumentException e) {
			// Also covers NumberFormatException.
			return null;
		}
	}

	private static LivestockCraftConfig readFile() {
		try {
			return ConfigFile.load(configDir()).config();
		} catch (IOException e) {
			LivestockCraft.LOGGER.error("Could not read {}; showing the values in use", ConfigFile.FILE_NAME, e);
			return LivestockCraft.config();
		}
	}

	private static Path configDir() {
		return LivestockCraft.xplat().configDir();
	}

	private static boolean validInt(String value, int max) {
		try {
			int number = Integer.parseInt(value.strip());
			return number >= 0 && number <= max;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	private static boolean validMultiplier(String value) {
		return validDouble(value, 0.0, LivestockCraftConfig.MAX_SPAWN_WEIGHT_MULTIPLIER);
	}

	private static boolean validDouble(String value, double min, double max) {
		try {
			double number = Double.parseDouble(value.strip());
			return number >= min && number <= max;
		} catch (NumberFormatException e) {
			return false;
		}
	}
}
