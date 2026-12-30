package fr.noltox.livestockcraft.resources;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import fr.noltox.livestockcraft.domestication.Climate;
import fr.noltox.livestockcraft.domestication.bovine.BuiltinPathRegistry;
import fr.noltox.livestockcraft.domestication.chicken.ChickenDomestication;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/**
 * Checks the mod's resource files without starting Minecraft: valid JSON, complete translations,
 * and GeckoLib and item assets that exist and are all used.
 * <p>
 * The folders come from system properties set by build-logic (configureTests): the real
 * {@code src/main/resources} and the datagen output, not a loader's processed copy.
 */
class ResourceValidationTest {

	private static final String NAMESPACE = "livestockcraft";
	private static final Gson GSON = new Gson();
	/** Folder of the extra animations of one model, inside a species folder. */
	private static final String CUSTOM_ANIMATIONS = "/custom/";
	/** Suffix of a shaved model, which has no textures of its own. */
	private static final String SHAVED = "_shave";

	private static final Path RESOURCES = folder("livestockcraft.resources");
	private static final Path GENERATED = folder("livestockcraft.generatedResources");
	private static final Path ASSETS = RESOURCES.resolve("assets").resolve(NAMESPACE);
	private static final Path GENERATED_ASSETS = GENERATED.resolve("assets").resolve(NAMESPACE);
	/** Suffix of the rooster texture of a chicken model, next to the hen's. */
	private static final String ROOSTER = "_rooster";
	/** Named Livestock Passport since it covers chickens. It keeps its released id: a new one would delete it from saves. */
	private static final String PASSPORT_KEY = "item." + NAMESPACE + ".cattle_passport";

	private static Path folder(String property) {
		String value = Objects.requireNonNull(System.getProperty(property),
			"System property " + property + " is not set: run the tests through Gradle");
		return Path.of(value);
	}

	@Test
	void resourceFoldersAreFound() throws IOException {
		assertFalse(files(ASSETS, ".json").isEmpty(), "No JSON file found under " + ASSETS);
	}

	@Test
	void everyJsonFileIsStrictlyValid() throws IOException {
		assertEquals(List.of(), invalidJsonFiles());
	}

	@Test
	void everyLanguageHasTheEnglishKeys() throws IOException {
		assertEquals(List.of(), languageKeyErrors());
	}

	@Test
	void itemAndBlockIdsMatchTheirEnglishNames() throws IOException {
		assertEquals(List.of(), itemIdErrors());
	}

	@Test
	void everyGeneratedItemTagIsTranslated() throws IOException {
		JsonObject english = jsonObject(ASSETS.resolve("lang/en_us.json"));
		Path tags = GENERATED.resolve("data").resolve(NAMESPACE).resolve("tags/item");
		for (Path tag : files(tags, ".json")) {
			String name = tags.relativize(tag).toString().replace('\\', '.').replace('/', '.');
			String key = "tag.item." + NAMESPACE + "." + name.substring(0, name.length() - ".json".length());
			assertTrue(english.has(key), "Missing item tag translation: " + key);
		}
	}

	@Test
	void everyAdvancementIsTranslated() throws IOException {
		JsonObject english = jsonObject(ASSETS.resolve("lang/en_us.json"));
		List<Path> advancements = files(GENERATED.resolve("data/livestockcraft/advancement/livestockcraft"), ".json");
		assertFalse(advancements.isEmpty(), "No generated advancement found");
		for (Path advancement : advancements) {
			JsonObject display = jsonObject(advancement).getAsJsonObject("display");
			for (String part : List.of("title", "description")) {
				String key = display.getAsJsonObject(part).get("translate").getAsString();
				assertTrue(english.has(key), "Missing advancement translation: " + key);
			}
		}
	}

	@Test
	void everyBovineBreedKeyIsTranslated() throws IOException {
		JsonObject english = jsonObject(ASSETS.resolve("lang/en_us.json"));
		// Every skin has a breed name, except the temperate Aurochs, which uses the entity name.
		Stream<String> skins = Stream.concat(BuiltinPathRegistry.INSTANCE.all().stream().flatMap(path -> path.skinIds().stream()),
			Stream.of("aurochs_tame_cold"));
		for (String skin : skins.filter(skin -> !"aurochs".equals(skin) && !"aurochs_tame".equals(skin)).distinct().toList()) {
			String key = "livestockcraft.breed." + skin;
			assertTrue(english.has(key), "en_us.json is missing breed translation key: " + key);
		}
	}

	@Test
	void everyChickenStageHasItsBreedNameAndLooks() throws IOException {
		JsonObject english = jsonObject(ASSETS.resolve("lang/en_us.json"));
		Set<String> textures = relativeNames(ASSETS.resolve("textures/entity/chicken"), ".png");
		Set<String> models = relativeNames(ASSETS.resolve("geo/entity/chicken"), ".geo.json");
		List<String> skins = Stream.of(Climate.values()).flatMap(climate -> ChickenDomestication.skinIds(climate).stream()).toList();
		for (String skin : skins) {
			assertTrue(models.containsAll(List.of(skin, ChickenDomestication.chickSkinId(skin))), skin);
			assertTrue(textures.contains(ChickenDomestication.roosterTexture(skin)), skin);
		}
		// The temperate Red Junglefowl, wild and tamed, uses the entity name.
		for (String skin : skins.subList(2, skins.size())) {
			assertTrue(english.has(ChickenDomestication.breedKey(skin)), skin);
		}
	}

	@Test
	void pigSnoutsPlayOnceAndUseTheControllerAnimationNames() throws IOException {
		for (String age : List.of("adult", "baby")) {
			Path file = ASSETS.resolve("animations/entity/pig/pig_" + age + ".animation.json");
			JsonObject clips = jsonObject(file).getAsJsonObject("animations");
			assertTrue(clips.keySet().containsAll(List.of("move.walk", "move.run", "misc.idle", "misc.groin",
				"misc.sleep_start", "misc.sleep_loop", "misc.sleep_stop")), age);
			JsonObject snout = clips.getAsJsonObject("misc.groin");
			assertFalse(snout.has("loop") && snout.get("loop").getAsBoolean(), age);
			assertEquals(Set.of("groin"), snout.getAsJsonObject("bones").keySet(), age);
		}
	}

	/**
	 * Each {@code geo/entity/<species>/<name>.geo.json} has {@code textures/entity/<species>/<name>.png} and a
	 * {@code eyelids.json} entry in that folder, for its closed-eye texture. Calf models ({@code _baby} suffix) share
	 * {@code animations/entity/<species>/<species>_baby.animation.json}, adults {@code <species>_adult.animation.json};
	 * the root bone is named after the species, and a {@code <name>_rooster.png} is a second texture of the same model.
	 * A model may add its own extra animations in {@code <species>/custom/<name>_<animation>.animation.json}. Every
	 * animated bone must exist in each model, or that part of the animation is lost on it.
	 */
	@Test
	void entityModelsHaveTheirTextureAndAnimationsAndNothingIsOrphaned() throws IOException {
		assertEquals(List.of(), entityAssetErrors());
	}

	@Test
	void humpsFollowTheBodyWithoutChangingItsAccessoryFit() throws IOException {
		Path models = ASSETS.resolve("geo/entity/bovine");
		for (var path : List.of(BuiltinPathRegistry.AMZ, BuiltinPathRegistry.NDAMA)) {
			for (String skin : path.skinIds()) {
				assertEquals("body", boneParents(models.resolve(skin + ".geo.json")).get("hump"), skin);
			}
		}
	}

	@Test
	void itemModelTexturesExistAndEveryItemTextureIsUsed() throws IOException {
		assertEquals(List.of(), itemModelErrors());
	}

	@Test
	void particleTexturesExistAndEveryParticleTextureIsUsed() throws IOException {
		assertEquals(List.of(), particleErrors());
	}

	@Test
	void accessoryModelsFollowTheBovineSkeleton() throws IOException {
		assertEquals(List.of(), accessoryAssetErrors());
	}

	@Test
	void blockModelsHaveTheirTextureAndAnimationsAndNothingIsOrphaned() throws IOException {
		assertEquals(List.of(), blockAssetErrors());
	}

	private static List<String> invalidJsonFiles() throws IOException {
		List<String> errors = new ArrayList<>();
		for (Path root : List.of(RESOURCES, GENERATED)) {
			for (Path file : files(root, ".json")) {
				try (JsonReader reader = new JsonReader(Files.newBufferedReader(file, UTF_8))) {
					reader.setStrictness(Strictness.STRICT);
					JsonElement value = GSON.getAdapter(JsonElement.class).read(reader);
					if (!value.isJsonObject()) {
						errors.add(relative(root, file) + ": the top-level value must be a JSON object");
					} else if (reader.peek() != JsonToken.END_DOCUMENT) {
						errors.add(relative(root, file) + ": unexpected content after the JSON value");
					}
				} catch (IOException | JsonParseException | IllegalStateException e) {
					errors.add(relative(root, file) + ": " + e.getMessage());
				}
			}
		}
		return errors;
	}

	private static List<String> languageKeyErrors() throws IOException {
		Path lang = ASSETS.resolve("lang");
		Set<String> english = jsonObject(lang.resolve("en_us.json")).keySet();
		List<String> errors = new ArrayList<>();
		for (Path file : files(lang, ".json")) {
			Set<String> keys = jsonObject(file).keySet();
			Set<String> missing = new TreeSet<>(english);
			missing.removeAll(keys);
			Set<String> extra = new TreeSet<>(keys);
			extra.removeAll(english);
			if (!missing.isEmpty()) {
				errors.add(file.getFileName() + " is missing " + missing);
			}
			if (!extra.isEmpty()) {
				errors.add(file.getFileName() + " has keys that en_us.json does not have: " + extra);
			}
		}
		return errors;
	}

	/**
	 * An item or block id is its English name in snake case, e.g. {@code bull_ring} for "Bull Ring". Like vanilla
	 * ({@code beef} is "Raw Beef"), the id of a raw food leaves out "raw".
	 */
	private static List<String> itemIdErrors() throws IOException {
		JsonObject english = jsonObject(ASSETS.resolve("lang/en_us.json"));
		List<String> errors = new ArrayList<>();
		for (Map.Entry<String, JsonElement> entry : english.entrySet()) {
			String key = entry.getKey();
			if (key.startsWith("item." + NAMESPACE + ".") || key.startsWith("block." + NAMESPACE + ".")) {
				String expected = Normalizer.normalize(entry.getValue().getAsString(), Normalizer.Form.NFD)
					.replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceFirst("^raw_", "");
				if (!key.endsWith("." + expected) && !PASSPORT_KEY.equals(key)) {
					errors.add(key + " should be named " + expected);
				}
			}
		}
		// An item without a name would escape the check above. The filled Milk Cans are extra models of milk_can.
		for (String item : names(GENERATED_ASSETS.resolve("models/item"), ".json")) {
			if (!item.endsWith("_filled") && !english.has("item." + NAMESPACE + "." + item)
				&& !english.has("block." + NAMESPACE + "." + item)) {
				errors.add("en_us.json is missing the name of item " + item);
			}
		}
		return errors;
	}

	private static List<String> entityAssetErrors() throws IOException {
		Set<String> models = relativeNames(ASSETS.resolve("geo/entity"), ".geo.json");
		Set<String> textures = relativeNames(ASSETS.resolve("textures/entity"), ".png");
		Set<String> animations = relativeNames(ASSETS.resolve("animations/entity"), ".animation.json");
		List<String> errors = new ArrayList<>();
		Set<String> expectedTextures = new TreeSet<>();
		Set<String> expectedAnimations = new TreeSet<>();
		Map<String, JsonObject> eyelids = new HashMap<>();
		Set<String> expectedEyelids = new TreeSet<>();
		for (String model : models) {
			int slash = model.lastIndexOf('/');
			if (slash <= 0) {
				errors.add("geo/entity/" + model + ".geo.json must live in a species subfolder (e.g. geo/entity/bovine/)");
				continue;
			}
			String species = model.substring(0, slash);
			String basename = model.substring(slash + 1);
			// A shaved model reuses the textures of its unshaved model.
			String textured = model.endsWith(SHAVED) ? model.substring(0, model.length() - SHAVED.length()) : model;
			if (!textures.contains(textured)) {
				errors.add("geo/entity/" + model + ".geo.json has no textures/entity/" + textured + ".png");
			}
			JsonObject speciesEyelids = eyelids.get(species);
			if (speciesEyelids == null) {
				speciesEyelids = jsonObject(ASSETS.resolve("textures/entity/" + species + "/eyelids.json"));
				eyelids.put(species, speciesEyelids);
			}
			String variant = "pig/wild_boar".equals(model) ? model + "_wild" : model + ROOSTER;
			for (String texture : textures.contains(variant) ? List.of(textured, variant) : List.of(textured)) {
				String textureName = texture.substring(slash + 1);
				expectedTextures.add(texture);
				expectedEyelids.add(species + "/" + textureName);
				if (!speciesEyelids.has(textureName)) {
					errors.add("textures/entity/" + species + "/eyelids.json has no eyelids of " + textureName);
				} else if (textures.contains(texture) && textured.equals(model)) {
					errors.addAll(eyelidErrors(texture, speciesEyelids.getAsJsonObject(textureName)));
				}
			}
			String animation = species + "/" + species + (basename.endsWith("_baby") ? "_baby" : "_adult");
			expectedAnimations.add(animation);
			if (animations.contains(animation)) {
				errors.addAll(geometryErrors(model, basename, animation));
			} else {
				errors.add("geo/entity/" + model + ".geo.json has no animations/entity/" + animation + ".animation.json");
			}
		}
		for (String animation : animations) {
			int custom = animation.indexOf(CUSTOM_ANIMATIONS);
			if (custom < 0) {
				continue;
			}
			// The longest model name prefix wins, so prim_holstein_dance belongs to prim_holstein, not holstein.
			String prefix = animation.substring(0, custom + 1) + animation.substring(custom + CUSTOM_ANIMATIONS.length());
			String owner = null;
			for (String model : models) {
				if (prefix.startsWith(model + "_") && (owner == null || model.length() > owner.length())) {
					owner = model;
				}
			}
			if (owner != null) {
				expectedAnimations.add(animation);
				errors.addAll(geometryErrors(owner, owner.substring(owner.lastIndexOf('/') + 1), animation));
			}
		}
		for (String texture : textures) {
			if (!expectedTextures.contains(texture)) {
				errors.add("textures/entity/" + texture + ".png is not used by any geo/entity model");
			}
		}
		eyelids.forEach((species, entries) -> entries.keySet().stream()
			.filter(name -> !expectedEyelids.contains(species + "/" + name))
			.forEach(name -> errors.add("textures/entity/" + species + "/eyelids.json has eyelids of no model: " + name)));
		for (String animation : animations) {
			if (!expectedAnimations.contains(animation)) {
				errors.add("animations/entity/" + animation + ".animation.json is not used by any geo/entity model");
			}
		}
		return errors;
	}

	/** Checks the model's identifier, its root bone, and that it has every bone its animation file animates. */
	private static List<String> geometryErrors(String model, String basename, String animation) throws IOException {
		String file = "geo/entity/" + model + ".geo.json";
		JsonObject geometry = jsonObject(ASSETS.resolve(file)).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
		List<String> errors = new ArrayList<>();
		String identifier = geometry.getAsJsonObject("description").get("identifier").getAsString();
		if (!identifier.equals("geometry." + NAMESPACE + "." + basename)) {
			errors.add(file + " has identifier " + identifier + ", expected geometry." + NAMESPACE + "." + basename);
		}
		Set<String> bones = new TreeSet<>();
		Set<String> roots = new TreeSet<>();
		for (JsonElement element : geometry.getAsJsonArray("bones")) {
			JsonObject bone = element.getAsJsonObject();
			bones.add(bone.get("name").getAsString());
			if (!bone.has("parent")) {
				roots.add(bone.get("name").getAsString());
			}
		}
		String species = model.substring(0, model.lastIndexOf('/'));
		if (!roots.equals(Set.of(species))) {
			errors.add(file + " has root bones " + roots + ", expected [" + species + "]");
		}
		Set<String> missing = new TreeSet<>();
		for (Map.Entry<String, JsonElement> entry
			: jsonObject(ASSETS.resolve("animations/entity/" + animation + ".animation.json")).getAsJsonObject("animations").entrySet()) {
			JsonObject animated = entry.getValue().getAsJsonObject().getAsJsonObject("bones");
			if (animated != null) {
				missing.addAll(animated.keySet());
			}
		}
		missing.removeAll(bones);
		if (!missing.isEmpty()) {
			errors.add(file + " lacks bones animated by " + animation + ".animation.json: " + missing);
		}
		return errors;
	}

	private static List<String> itemModelErrors() throws IOException {
		Set<String> referenced = new TreeSet<>();
		List<String> errors = new ArrayList<>();
		List<Path> models = new ArrayList<>();
		models.addAll(files(ASSETS.resolve("models/item"), ".json"));
		models.addAll(files(GENERATED_ASSETS.resolve("models/item"), ".json"));
		for (Path model : models) {
			JsonObject json = jsonObject(model);
			if (json.has("overrides")) {
				for (JsonElement element : json.getAsJsonArray("overrides")) {
					String id = element.getAsJsonObject().get("model").getAsString();
					if (!id.startsWith(NAMESPACE + ":")) {
						continue;
					}
					String path = id.substring(NAMESPACE.length() + 1);
					if (!Files.isRegularFile(ASSETS.resolve("models").resolve(path + ".json"))
						&& !Files.isRegularFile(GENERATED_ASSETS.resolve("models").resolve(path + ".json"))) {
						errors.add("models/item/" + model.getFileName() + " override uses missing model " + id);
					}
				}
			}
			if (!json.has("textures")) {
				continue;
			}
			for (Map.Entry<String, JsonElement> layer : json.getAsJsonObject("textures").entrySet()) {
				String id = layer.getValue().getAsString();
				if (!id.startsWith(NAMESPACE + ":")) {
					continue; // vanilla or another mod's texture
				}
				String path = id.substring(NAMESPACE.length() + 1);
				referenced.add(path);
				if (!Files.isRegularFile(ASSETS.resolve("textures").resolve(path + ".png"))) {
					errors.add("models/item/" + model.getFileName() + " uses missing texture " + id);
				}
			}
		}
		for (String texture : relativeNames(ASSETS.resolve("textures/item"), ".png")) {
			if (!referenced.contains("item/" + texture)) {
				errors.add("textures/item/" + texture + ".png is not used by any item model");
			}
		}
		return errors;
	}

	private static List<String> particleErrors() throws IOException {
		Set<String> referenced = new TreeSet<>();
		List<String> errors = new ArrayList<>();
		for (Path particle : files(ASSETS.resolve("particles"), ".json")) {
			for (JsonElement texture : jsonObject(particle).getAsJsonArray("textures")) {
				String id = texture.getAsString();
				if (!id.startsWith(NAMESPACE + ":")) {
					continue; // vanilla or another mod's texture
				}
				String path = id.substring(NAMESPACE.length() + 1);
				referenced.add(path);
				if (!Files.isRegularFile(ASSETS.resolve("textures/particle").resolve(path + ".png"))) {
					errors.add("particles/" + particle.getFileName() + " uses missing texture " + id);
				}
			}
		}
		for (String texture : names(ASSETS.resolve("textures/particle"), ".png")) {
			if (!referenced.contains(texture)) {
				errors.add("textures/particle/" + texture + ".png is not used by any particle");
			}
		}
		return errors;
	}

	/**
	 * Each {@code geo/accessory/bovine/<name>.geo.json} follows the bovine skeleton: its identifier, the
	 * {@code bovine} root, and only bones every adult model has under the same parent, since
	 * {@code BovineAccessoryLayer} copies the animated bones onto it by name.
	 */
	private static List<String> accessoryAssetErrors() throws IOException {
		List<Map<String, String>> adults = new ArrayList<>();
		for (String model : names(ASSETS.resolve("geo/entity/bovine"), ".geo.json")) {
			if (!model.endsWith("_baby")) {
				adults.add(boneParents(ASSETS.resolve("geo/entity/bovine/" + model + ".geo.json")));
			}
		}
		Set<String> accessories = names(ASSETS.resolve("geo/accessory/bovine"), ".geo.json");
		Set<String> accessoryTextures = names(ASSETS.resolve("textures/accessory/bovine"), ".png");
		List<String> errors = new ArrayList<>();
		if (accessories.isEmpty()) {
			errors.add("No accessory model found under geo/accessory/bovine");
		}
		for (String model : accessories) {
			if (!accessoryTextures.contains(model)) {
				errors.add("geo/accessory/bovine/" + model + ".geo.json has no textures/accessory/bovine/" + model + ".png");
			}
			String file = "geo/accessory/bovine/" + model + ".geo.json";
			JsonObject geometry = jsonObject(ASSETS.resolve(file)).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
			String identifier = geometry.getAsJsonObject("description").get("identifier").getAsString();
			if (!identifier.equals("geometry." + NAMESPACE + "." + model)) {
				errors.add(file + " has identifier " + identifier + ", expected geometry." + NAMESPACE + "." + model);
			}
			for (Map.Entry<String, String> bone : boneParents(ASSETS.resolve(file)).entrySet()) {
				if (adults.stream().anyMatch(adult -> !bone.getValue().equals(adult.get(bone.getKey())))) {
					errors.add(file + " bone " + bone.getKey() + " (parent '" + bone.getValue()
						+ "') is not in every adult bovine model under that parent");
				}
			}
		}
		for (String texture : accessoryTextures) {
			if (!accessories.contains(texture)) {
				errors.add("textures/accessory/bovine/" + texture + ".png is not used by any geo/accessory/bovine model");
			}
		}
		return errors;
	}

	private static List<String> blockAssetErrors() throws IOException {
		Set<String> models = names(ASSETS.resolve("geo/block"), ".geo.json");
		Set<String> textures = relativeNames(ASSETS.resolve("textures/block"), ".png");
		Set<String> animations = names(ASSETS.resolve("animations/block"), ".animation.json");
		List<String> errors = new ArrayList<>();
		for (String model : models) {
			if (!textures.contains(model)) {
				errors.add("geo/block/" + model + ".geo.json has no textures/block/" + model + ".png");
			}
			if (!animations.contains(model)) {
				errors.add("geo/block/" + model + ".geo.json has no animations/block/" + model + ".animation.json");
				continue;
			}
			String file = "geo/block/" + model + ".geo.json";
			JsonObject geometry = jsonObject(ASSETS.resolve(file)).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
			String identifier = geometry.getAsJsonObject("description").get("identifier").getAsString();
			if (!identifier.equals("geometry." + NAMESPACE + "." + model)) {
				errors.add(file + " has identifier " + identifier + ", expected geometry." + NAMESPACE + "." + model);
			}
			Set<String> bones = new TreeSet<>();
			for (JsonElement element : geometry.getAsJsonArray("bones")) {
				bones.add(element.getAsJsonObject().get("name").getAsString());
			}
			Set<String> missing = new TreeSet<>();
			for (Map.Entry<String, JsonElement> entry : jsonObject(ASSETS.resolve("animations/block/" + model + ".animation.json"))
				.getAsJsonObject("animations").entrySet()) {
				JsonObject animated = entry.getValue().getAsJsonObject().getAsJsonObject("bones");
				if (animated != null) {
					missing.addAll(animated.keySet());
				}
			}
			missing.removeAll(bones);
			if (!missing.isEmpty()) {
				errors.add(file + " lacks bones animated by animations/block/" + model + ".animation.json: " + missing);
			}
		}
		checkBlockTextures(models, textures, errors);
		for (String animation : animations) {
			if (!models.contains(animation)) {
				errors.add("animations/block/" + animation + ".animation.json is not used by any geo/block model");
			}
		}
		return errors;
	}

	private static void checkBlockTextures(Set<String> geoModels, Set<String> textures, List<String> errors) throws IOException {
		Set<String> referenced = new TreeSet<>();
		String prefix = NAMESPACE + ":block/";
		for (Path root : List.of(ASSETS, GENERATED_ASSETS)) {
			for (Path model : files(root.resolve("models/block"), ".json")) {
				JsonObject bindings = jsonObject(model).getAsJsonObject("textures");
				if (bindings == null) {
					continue;
				}
				for (JsonElement value : bindings.asMap().values()) {
					String id = value.getAsString();
					if (id.startsWith(prefix)) {
						String texture = id.substring(prefix.length());
						referenced.add(texture);
						if (!textures.contains(texture)) {
							errors.add(relative(root, model) + " uses missing texture " + id);
						}
					}
				}
			}
		}
		for (String texture : textures) {
			// GeckoLib models may select a texture variant in Java.
			if (!referenced.contains(texture) && !geoModels.contains(texture)
				&& geoModels.stream().noneMatch(model -> texture.startsWith(model + "_"))) {
				errors.add("textures/block/" + texture + ".png is not used by any block model");
			}
		}
	}

	/** Bone name to parent name, an empty parent for a root bone. */
	private static Map<String, String> boneParents(Path model) throws IOException {
		Map<String, String> parents = new HashMap<>();
		JsonObject geometry = jsonObject(model).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
		for (JsonElement element : geometry.getAsJsonArray("bones")) {
			JsonObject bone = element.getAsJsonObject();
			parents.put(bone.get("name").getAsString(), bone.has("parent") ? bone.get("parent").getAsString() : "");
		}
		return parents;
	}

	/**
	 * Cold and warm milk bake a cake through our own recipe on the common milk tag. The vanilla cake is never overridden,
	 * so other mods and datapacks that change it keep working.
	 */
	@Test
	void cakeAcceptsEveryMilkBucket() throws IOException {
		assertFalse(Files.exists(GENERATED.resolve("data/minecraft/recipe")), "vanilla recipes must not be overridden");
		JsonObject cake = jsonObject(GENERATED.resolve("data/livestockcraft/recipe/cake.json"));
		assertEquals("c:buckets/milk", cake.getAsJsonObject("key").getAsJsonObject("A").get("tag").getAsString());
		String milk = jsonObject(GENERATED.resolve("data/c/tags/item/buckets/milk.json")).get("values").toString();
		for (String bucket : List.of("minecraft:milk_bucket", "livestockcraft:alpine_milk_bucket", "livestockcraft:zebu_milk_bucket")) {
			assertTrue(milk.contains('"' + bucket + '"'), bucket + " missing from c:buckets/milk");
		}
	}

	@Test
	void cakeAndFabricPumpkinPieUseTheCommonEggTag() throws IOException {
		Path recipes = GENERATED.resolve("data/livestockcraft/recipe");
		JsonObject cake = jsonObject(recipes.resolve("cake.json"));
		assertEquals("c:eggs", cake.getAsJsonObject("key").getAsJsonObject("E").get("tag").getAsString());
		JsonObject pie = jsonObject(recipes.resolve("pumpkin_pie.json"));
		assertTrue(pie.getAsJsonArray("ingredients").asList().stream().map(JsonElement::getAsJsonObject)
			.anyMatch(entry -> entry.has("tag") && "c:eggs".equals(entry.get("tag").getAsString())));
		JsonObject eggs = jsonObject(GENERATED.resolve("data/c/tags/item/eggs.json"));
		assertFalse(eggs.has("replace") && eggs.get("replace").getAsBoolean());
		List<String> values = eggs.getAsJsonArray("values").asList().stream().map(JsonElement::getAsString).toList();
		assertTrue(values.containsAll(List.of("livestockcraft:cold_egg", "livestockcraft:warm_egg")));
		assertFalse(values.contains("minecraft:egg"), "Both loaders already provide the vanilla egg");
	}

	/** The crafting recipes of the mod items are generated, the pouch gives 4 and the grinder takes any wooden slab. */
	@Test
	void craftingRecipesAreGenerated() throws IOException {
		Path recipes = GENERATED.resolve("data/livestockcraft/recipe");
		for (String item : List.of("cattle_passport", "bull_rope", "milk_can", "excellence_pouch", "meat_grinder",
			"electric_meat_grinder", "chicken_nest", "chicken_coop")) {
			JsonObject recipe = jsonObject(recipes.resolve(item + ".json"));
			assertEquals("livestockcraft:" + item, recipe.getAsJsonObject("result").get("id").getAsString());
		}
		JsonObject passport = jsonObject(recipes.resolve("cattle_passport.json"));
		assertEquals("minecraft:meat", passport.getAsJsonObject("key").getAsJsonObject("M").get("tag").getAsString());
		JsonObject pouch = jsonObject(recipes.resolve("excellence_pouch.json"));
		assertEquals(4, pouch.getAsJsonObject("result").get("count").getAsInt());
		JsonObject grinder = jsonObject(recipes.resolve("meat_grinder.json"));
		assertEquals("minecraft:wooden_slabs", grinder.getAsJsonObject("key").getAsJsonObject("S").get("tag").getAsString());
		JsonObject electric = jsonObject(recipes.resolve("electric_meat_grinder.json"));
		assertEquals("livestockcraft:meat_grinder", electric.getAsJsonObject("key").getAsJsonObject("G").get("item").getAsString());
	}

	/** Every eyelid pixel lies inside its texture: a pixel outside would be skipped in game. */
	private static List<String> eyelidErrors(String texture, JsonObject eyelids) throws IOException {
		BufferedImage image = Objects.requireNonNull(ImageIO.read(ASSETS.resolve("textures/entity/" + texture + ".png").toFile()));
		List<String> errors = new ArrayList<>();
		for (Map.Entry<String, JsonElement> color : eyelids.entrySet()) {
			for (JsonElement pixel : color.getValue().getAsJsonArray()) {
				int x = pixel.getAsJsonArray().get(0).getAsInt();
				int y = pixel.getAsJsonArray().get(1).getAsInt();
				if (x >= image.getWidth() || y >= image.getHeight()) {
					errors.add("eyelids.json pixel " + pixel + " is outside textures/entity/" + texture + ".png");
				}
			}
		}
		return errors;
	}

	private static JsonObject jsonObject(Path file) throws IOException {
		try (Reader reader = Files.newBufferedReader(file, UTF_8)) {
			return GSON.fromJson(reader, JsonObject.class);
		}
	}

	/** {@code file} relative to {@code root}, with '/' separators on every OS. */
	private static String relative(Path root, Path file) {
		return root.relativize(file).toString().replace('\\', '/');
	}

	/** Relative slash-separated paths under {@code folder} ending with {@code suffix}, without the suffix. */
	private static Set<String> relativeNames(Path folder, String suffix) throws IOException {
		Set<String> names = new TreeSet<>();
		for (Path file : files(folder, suffix)) {
			String path = relative(folder, file);
			names.add(path.substring(0, path.length() - suffix.length()));
		}
		return names;
	}

	/** File names in {@code folder} ending with {@code suffix}, without the suffix. */
	private static Set<String> names(Path folder, String suffix) throws IOException {
		Set<String> names = new TreeSet<>();
		for (Path file : files(folder, suffix)) {
			String name = file.getFileName().toString();
			names.add(name.substring(0, name.length() - suffix.length()));
		}
		return names;
	}

	/** Regular files under {@code root} (recursively) whose name ends with {@code suffix}, sorted. */
	private static List<Path> files(Path root, String suffix) throws IOException {
		if (!Files.isDirectory(root)) {
			return List.of();
		}
		try (Stream<Path> walk = Files.walk(root)) {
			return walk.filter(Files::isRegularFile)
				.filter(file -> file.getFileName().toString().endsWith(suffix))
				.sorted()
				.toList();
		}
	}
}
