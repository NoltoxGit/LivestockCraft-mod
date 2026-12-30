package fr.noltox.livestockcraft.client;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.config.ChickenConfig;
import fr.noltox.livestockcraft.config.ConfigFile;
import fr.noltox.livestockcraft.config.LivestockCraftConfig;
import fr.noltox.livestockcraft.domestication.DomesticationConfig;
import fr.noltox.livestockcraft.domestication.chicken.LayTime;
import fr.noltox.livestockcraft.rodeo.RodeoConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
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
import java.util.Locale;
import java.util.function.Predicate;

/**
 * In-game editor for {@code livestockcraft.toml}, opened from Mod Menu (Fabric) or the Mods screen (NeoForge).
 * It edits the file only: like a manual edit, changes apply after a restart.
 */
public class LivestockCraftConfigScreen extends Screen {

	private static final int FIRST_ROW_Y = 40;
	/** The longest page (7 rows) fits the smallest screen, 240 pixels high. */
	private static final int ROW_HEIGHT = 22;
	private static final int BUTTON_WIDTH = 100;
	private static final int FIELD_WIDTH = 150;
	private static final int VALID_COLOR = 0xE0E0E0;
	private static final int INVALID_COLOR = 0xFF5555;

	private final Screen parent;
	private final List<Row> rows = new ArrayList<>();
	/** Species whose settings are shown; kept when the window is resized. */
	private Page page = Page.BOVINES;
	private EditBox steps;
	private EditBox cooldown;
	private EditBox multiplier;
	private CycleButton<Boolean> reduceCows;
	private CycleButton<Boolean> rodeoEnabled;
	private EditBox rodeoDifficulty;
	private EditBox pigMultiplier;
	private EditBox digStart;
	private EditBox digEnd;
	private CycleButton<Boolean> reducePigs;
	private EditBox chickenMultiplier;
	private CycleButton<Boolean> reduceChickens;
	private EditBox stage0LayTime;
	private EditBox stage50LayTime;
	private EditBox stage75LayTime;
	private EditBox stage100LayTime;
	private Button doneButton;

	/** One page of settings per species. */
	private enum Page {
		BOVINES,
		CHICKENS,
		PIGS;

		Component label() {
			return Component.translatable("livestockcraft.config.page." + name().toLowerCase(Locale.ROOT));
		}
	}

	/** A label on the left and its widget on the right, on one page or on every page when {@code page} is null. */
	private record Row(Component label, AbstractWidget widget, @Nullable Page page) {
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
		steps = addField("stepsGainedPerBirth", null, FIRST_ROW_Y, String.valueOf(config.domestication().stepsGainedPerBirth()),
			value -> validInt(value, DomesticationConfig.MAX_STEPS_GAINED_PER_BIRTH));
		addBovineRows(config);
		addChickenRows(config.chickens());
		int pigY = FIRST_ROW_Y + ROW_HEIGHT;
		pigMultiplier = addField("pigSpawnWeightMultiplier", Page.PIGS, pigY, String.valueOf(config.pigs().spawnWeightMultiplier()),
			LivestockCraftConfigScreen::validMultiplier);
		reducePigs = addSwitch("reduceVanillaPigWeight", Page.PIGS, pigY += ROW_HEIGHT, config.pigs().reduceVanillaPigWeight());
		digStart = addField(
			"digMinutes0", Page.PIGS, pigY += ROW_HEIGHT, config.pigs().start().toString(), LivestockCraftConfigScreen::validLayTime);
		digEnd = addField(
			"digMinutes100", Page.PIGS, pigY + ROW_HEIGHT, config.pigs().end().toString(), LivestockCraftConfigScreen::validLayTime);

		doneButton = addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> saveAndClose())
			.bounds(width / 2 - 155, height - 28, BUTTON_WIDTH, 20).build());
		addRenderableWidget(CycleButton.builder(Page::label).withValues(Page.values()).withInitialValue(page).displayOnlyValue()
			.create(width / 2 - 50, height - 28, BUTTON_WIDTH, 20, Component.translatable("livestockcraft.config.page"),
				(button, value) -> showPage(value)));
		addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
			.bounds(width / 2 + 55, height - 28, BUTTON_WIDTH, 20).build());
		showPage(page);
		updateValidity();
	}

	private void addBovineRows(LivestockCraftConfig config) {
		int y = FIRST_ROW_Y + ROW_HEIGHT;
		cooldown = addField("cooldownSeconds", Page.BOVINES, y, String.valueOf(config.milkCooldownSeconds()),
			value -> validInt(value, LivestockCraftConfig.MAX_MILK_COOLDOWN_SECONDS));
		multiplier = addField("bovineSpawnWeightMultiplier", Page.BOVINES, y += ROW_HEIGHT,
			String.valueOf(config.bovineSpawnWeightMultiplier()), LivestockCraftConfigScreen::validMultiplier);
		reduceCows = addSwitch("reduceVanillaCowWeight", Page.BOVINES, y += ROW_HEIGHT, config.reduceVanillaCowWeight());
		rodeoEnabled = addSwitch("rodeoEnabled", Page.BOVINES, y += ROW_HEIGHT, config.rodeo().enabled());
		rodeoDifficulty = addField("rodeoDifficultyMultiplier", Page.BOVINES, y + ROW_HEIGHT,
			String.valueOf(config.rodeo().difficultyMultiplier()),
			value -> validDouble(value, RodeoConfig.MIN_DIFFICULTY, RodeoConfig.MAX_DIFFICULTY));
	}

	private void addChickenRows(ChickenConfig config) {
		int y = FIRST_ROW_Y + ROW_HEIGHT;
		chickenMultiplier = addField("chickenSpawnWeightMultiplier", Page.CHICKENS, y,
			String.valueOf(config.spawnWeightMultiplier()), LivestockCraftConfigScreen::validMultiplier);
		reduceChickens = addSwitch("reduceVanillaChickenWeight", Page.CHICKENS, y += ROW_HEIGHT, config.reduceVanillaChickenWeight());
		ChickenConfig defaults = ChickenConfig.DEFAULT;
		stage0LayTime = addLayTime("0-25%", y += ROW_HEIGHT, config.stage0LayTime(),
			defaults.stage0LayTime());
		stage50LayTime = addLayTime("50%", y += ROW_HEIGHT, config.stage50LayTime(), defaults.stage50LayTime());
		stage75LayTime = addLayTime("75%", y += ROW_HEIGHT, config.stage75LayTime(), defaults.stage75LayTime());
		stage100LayTime = addLayTime("100%", y + ROW_HEIGHT, config.stage100LayTime(), defaults.stage100LayTime());
	}

	/** Shows the rows of {@code shown} and hides the others, which keep their values. */
	private void showPage(Page shown) {
		page = shown;
		rows.forEach(row -> row.widget().visible = isShown(row));
	}

	private boolean isShown(Row row) {
		return row.page() == null || row.page() == page;
	}

	private EditBox addField(String key, @Nullable Page rowPage, int y, String value, Predicate<String> valid) {
		return addField(Component.translatable("livestockcraft.config." + key),
			Component.translatable("livestockcraft.config." + key + ".tooltip"), rowPage, y, value, valid);
	}

	private EditBox addLayTime(String stage, int y, LayTime value, LayTime defaultValue) {
		return addField(Component.translatable("livestockcraft.config.layMinutes", stage),
			Component.translatable("livestockcraft.config.layMinutes.tooltip", defaultValue.toString()),
			Page.CHICKENS, y, value.toString(), LivestockCraftConfigScreen::validLayTime);
	}

	/** Adds a labelled text field; its text turns red and blocks saving while {@code valid} rejects it. */
	private EditBox addField(Component label, Component tooltip, @Nullable Page rowPage, int y, String value, Predicate<String> valid) {
		EditBox box = addRenderableWidget(new EditBox(font, width / 2 + 5, y, FIELD_WIDTH, 20, label));
		rows.add(new Row(label, box, rowPage));
		box.setMaxLength(64);
		box.setValue(value);
		box.setTooltip(Tooltip.create(tooltip));
		box.setResponder(text -> {
			box.setTextColor(valid.test(text) ? VALID_COLOR : INVALID_COLOR);
			updateValidity();
		});
		box.setTextColor(valid.test(value) ? VALID_COLOR : INVALID_COLOR);
		return box;
	}

	private CycleButton<Boolean> addSwitch(String key, Page rowPage, int y, boolean value) {
		Component label = Component.translatable("livestockcraft.config." + key);
		CycleButton<Boolean> button = addRenderableWidget(CycleButton.onOffBuilder(value)
			.displayOnlyValue()
			.withTooltip(state -> Tooltip.create(Component.translatable("livestockcraft.config." + key + ".tooltip")))
			.create(width / 2 + 5, y, FIELD_WIDTH, 20, label));
		rows.add(new Row(label, button, rowPage));
		return button;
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
			if (isShown(row)) {
				graphics.drawString(font, row.label(), width / 2 - 155, row.widget().getY() + 6, 0xFFFFFF);
			}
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
			return new LivestockCraftConfig(new DomesticationConfig(Integer.parseInt(steps.getValue().strip())),
				new RodeoConfig(rodeoEnabled.getValue(), Double.parseDouble(rodeoDifficulty.getValue().strip())),
				Integer.parseInt(cooldown.getValue().strip()), Double.parseDouble(multiplier.getValue().strip()),
				reduceCows.getValue(),
				new ChickenConfig(Double.parseDouble(chickenMultiplier.getValue().strip()), reduceChickens.getValue(),
					LayTime.parse(stage0LayTime.getValue()), LayTime.parse(stage50LayTime.getValue()),
					LayTime.parse(stage75LayTime.getValue()), LayTime.parse(stage100LayTime.getValue())),
				new fr.noltox.livestockcraft.config.PigConfig(Double.parseDouble(pigMultiplier.getValue().strip()),
					reducePigs.getValue(), LayTime.parse(digStart.getValue()), LayTime.parse(digEnd.getValue())));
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

	private static boolean validLayTime(String value) {
		try {
			return LayTime.parse(value).minMinutes() > 0;
		} catch (IllegalArgumentException e) {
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
