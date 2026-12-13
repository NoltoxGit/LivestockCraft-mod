package fr.noltox.livestockcraft.client.render;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/** Boxes come from the real models, in pixels relative to the bone pivot. */
class AccessoryFitTest {

	private static final float[] REFERENCE_BARREL = {-6, -11, -7, 6, 2, 3};
	private static final float[] REFERENCE_CHEST = {-6.5F, 2, -8, 6.5F, 11, 4};
	private static final List<float[]> REFERENCE_BODY = List.of(REFERENCE_BARREL, REFERENCE_CHEST);
	private static final List<float[]> BLACK_ANGUS_BODY = List.of(new float[] {-6, -12, -7, 6, 2, 3},
		new float[] {-6.5F, 2, -9, 6.5F, 12, 5});

	private static final float[] REFERENCE_HEAD = {-4, -4, -6, 4, 4, 0};
	private static final float[] REFERENCE_HORN = {-8, 1, -5, -4, 3, -3};
	/** Black Angus head and muzzle: its pivot moved one pixel forward with its cubes. */
	private static final List<float[]> BLACK_ANGUS_HEAD = List.of(new float[] {-4, -4, -6, 4, 4, 0},
		new float[] {-3, -4, -8, 3, 0, -6});

	@Test
	void sashChestFollowsTheDeeperBlackAngusChest() {
		float[] sashChest = {-6.85F, 1.65F, -8.35F, 6.85F, 11.35F, 4.35F};
		assertEquals(1, AccessoryFit.nearest(REFERENCE_BODY, sashChest));
		assertEquals(1, AccessoryFit.counterpart(BLACK_ANGUS_BODY, REFERENCE_CHEST));
		float[] chest = BLACK_ANGUS_BODY.get(1);
		assertEquals(5 + 0.35F * 14 / 12, AccessoryFit.map(REFERENCE_CHEST, chest, 2, 4.35F), 1.0E-4F);
		assertEquals(-9, AccessoryFit.map(REFERENCE_CHEST, chest, 2, -8), 1.0E-4F);
		assertEquals(12, AccessoryFit.map(REFERENCE_CHEST, chest, 1, 11), 1.0E-4F);
	}

	@Test
	void sashBarrelFollowsTheLongerAngusBarrel() {
		assertEquals(0, AccessoryFit.counterpart(BLACK_ANGUS_BODY, REFERENCE_BARREL));
		float[] barrel = BLACK_ANGUS_BODY.get(0);
		assertEquals(-12, AccessoryFit.map(REFERENCE_BARREL, barrel, 1, -11), 1.0E-4F);
		assertEquals(2, AccessoryFit.map(REFERENCE_BARREL, barrel, 1, 2), 1.0E-4F);
		assertEquals(3, AccessoryFit.map(REFERENCE_BARREL, barrel, 2, 3), 1.0E-4F);
	}

	@Test
	void headThatOnlyMovedWithItsPivotStaysTheSame() {
		assertEquals(0, AccessoryFit.counterpart(BLACK_ANGUS_HEAD, REFERENCE_HEAD));
		for (int axis = 0; axis < 3; axis++) {
			assertEquals(4.6F, AccessoryFit.map(REFERENCE_HEAD, BLACK_ANGUS_HEAD.get(0), axis, 4.6F), 1.0E-4F);
		}
	}

	@Test
	void crownOnTopOfTheHeadIsNotTakenByAHorn() {
		float[] crownSide = {3.4F, 3.4F, -6.6F, 5.6F, 6.6F, 0.6F};
		assertEquals(0, AccessoryFit.nearest(List.of(REFERENCE_HEAD, REFERENCE_HORN), crownSide));
	}

	@Test
	void hornWithoutCounterpartOnAPolledBreedIsLeftAlone() {
		assertEquals(-1, AccessoryFit.counterpart(BLACK_ANGUS_HEAD, REFERENCE_HORN));
		assertEquals(-1, AccessoryFit.nearest(List.of(), REFERENCE_HORN));
	}

	@Test
	void negativeZeroRotationIsNotARotation() {
		assertFalse(AccessoryFit.isRotated(-0.0, -0.0, 0.0));
		assertTrue(AccessoryFit.isRotated(0, Math.toRadians(-57.5), 0));
	}

	@Test
	void flatFaceKeepsItsOffset() {
		float[] tail = {-2, -11.5F, -9, 2, -11.5F, 3};
		float[] lowerTail = {-2, -12.5F, -9, 2, -12.5F, 3};
		assertEquals(-12.5F, AccessoryFit.map(tail, lowerTail, 1, -11.5F), 1.0E-4F);
	}

	/**
	 * A new adult breed must keep, in each bone, a cube matching every reference cube an accessory wraps (its inflated
	 * cubes): otherwise that accessory is not fitted on the breed and clips into its body or floats above it.
	 */
	@Test
	void everyAdultBreedFitsEveryAccessory() throws IOException {
		assertEquals(List.of(), fitErrors());
	}

	private static List<String> fitErrors() throws IOException {
		Path geo = Path.of(Objects.requireNonNull(System.getProperty("livestockcraft.resources"),
			"run the tests through Gradle")).resolve("assets/livestockcraft/geo");
		Map<String, List<float[]>> reference = boxes(geo.resolve("entity/bovine/aurochs_tame.geo.json"));
		List<String> errors = new ArrayList<>();
		for (Path breedFile : files(geo.resolve("entity/bovine"))) {
			if (breedFile.getFileName().toString().endsWith("_baby.geo.json")) {
				continue;
			}
			Map<String, List<float[]>> breed = boxes(breedFile);
			for (Path accessoryFile : files(geo.resolve("accessory/bovine"))) {
				for (Map.Entry<String, List<float[]>> bone : boxes(accessoryFile).entrySet()) {
					List<float[]> referenceCubes = reference.getOrDefault(bone.getKey(), List.of());
					for (float[] cube : bone.getValue()) {
						int matched = AccessoryFit.nearest(referenceCubes, cube);
						if (cube[6] > 0 && (matched < 0
							|| AccessoryFit.counterpart(breed.getOrDefault(bone.getKey(), List.of()), referenceCubes.get(matched)) < 0)) {
							errors.add(accessoryFile.getFileName() + " (" + bone.getKey() + ") does not fit " + breedFile.getFileName());
						}
					}
				}
			}
		}
		return errors;
	}

	private static List<Path> files(Path folder) throws IOException {
		try (Stream<Path> files = Files.list(folder)) {
			return files.filter(file -> file.toString().endsWith(".geo.json")).sorted().toList();
		}
	}

	/** Cube boxes by bone name, relative to the bone pivot, inflate included; index 6 holds the inflate. */
	private static Map<String, List<float[]>> boxes(Path model) throws IOException {
		JsonObject geometry;
		try (Reader reader = Files.newBufferedReader(model, UTF_8)) {
			geometry = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0)
				.getAsJsonObject();
		}
		Map<String, List<float[]>> boxes = new HashMap<>();
		for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
			JsonObject bone = boneElement.getAsJsonObject();
			List<float[]> cubes = new ArrayList<>();
			if (bone.has("cubes")) {
				for (JsonElement cubeElement : bone.getAsJsonArray("cubes")) {
					JsonObject cube = cubeElement.getAsJsonObject();
					float inflate = cube.has("inflate") ? cube.get("inflate").getAsFloat() : 0;
					float[] box = new float[7];
					for (int axis = 0; axis < 3; axis++) {
						float start = cube.getAsJsonArray("origin").get(axis).getAsFloat()
							- bone.getAsJsonArray("pivot").get(axis).getAsFloat();
						box[axis] = start - inflate;
						box[axis + 3] = start + cube.getAsJsonArray("size").get(axis).getAsFloat() + inflate;
					}
					box[6] = inflate;
					cubes.add(box);
				}
			}
			boxes.put(bone.get("name").getAsString(), cubes);
		}
		return boxes;
	}
}
