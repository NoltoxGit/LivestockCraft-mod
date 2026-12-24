package fr.noltox.livestockcraft.client.render.bovine;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
import org.jetbrains.annotations.Nullable;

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

	/** Highland: an inflated coat wraps the skin cube; accessories go over the coat, not under it. */
	@Test
	void accessoryFitsTheCoatOverTheSkin() {
		float[] skin = {-6, -12, -7, 6, 2, 4};
		float[] coat = {-6.36F, -12.36F, -9.36F, 6.36F, 2.36F, 4.36F};
		float[] udder = {-3, -11, -9, 3, -3, -6};
		float[] sashBand = {-6.35F, -5, -7.35F, 6.35F, -3, 3.35F};
		assertEquals(List.of(coat[0], coat[1], coat[2], coat[3], coat[4], coat[5]),
			asList(AccessoryFit.target(List.of(skin, coat, udder), REFERENCE_BARREL, List.of(sashBand))));
	}

	/** A woolly breed: a coat two pixels thick is mostly outside the skin, but still a layer of it. */
	@Test
	void accessoryFitsAThickCoat() {
		float[] skin = {-6, -12, -7, 6, 2, 4};
		float[] coat = {-8, -14, -9, 8, 4, 6};
		float[] sashBand = {-6.35F, -5, -7.35F, 6.35F, -3, 3.35F};
		assertEquals(asList(coat), asList(AccessoryFit.target(List.of(skin, coat), REFERENCE_BARREL, List.of(sashBand))));
	}

	/** Every cube of one accessory on one body part shares its target, so a crown does not split around a tuft. */
	@Test
	void cubesOfOneAccessoryShareTheirTarget() {
		float[] tuft = {-4.5F, 1, -6.5F, 4.5F, 5, 0.5F};
		float[] crownTop = {-4.4F, 3.6F, -6.4F, 4.4F, 4.6F, 0.4F};
		float[] lowFlower = {4, -1, -3, 4.6F, 0, -2};
		float[] alone = AccessoryFit.target(List.of(REFERENCE_HEAD, tuft), REFERENCE_HEAD, List.of(lowFlower));
		float[] together = AccessoryFit.target(List.of(REFERENCE_HEAD, tuft), REFERENCE_HEAD, List.of(lowFlower, crownTop));
		assertEquals(asList(REFERENCE_HEAD), asList(alone));
		assertEquals(5, asList(together).get(4), 1.0E-4F);
	}

	/** A bone the bovine does not have does not move: its children keep the shift of the bone above it. */
	@Test
	void unsyncedBonePassesItsParentShiftDown() {
		assertEquals(-1, AccessoryFit.shiftForChildren(false, 0, -1), 1.0E-4F);
		assertEquals(-2, AccessoryFit.shiftForChildren(true, -2, -1), 1.0E-4F);
	}

	/** Aberdeenshire: the tuft on top of the head lifts a crown but not a halter around the muzzle. */
	@Test
	void tuftOnlyMovesTheAccessoriesItTouches() {
		float[] tuft = {-4.5F, 1, -6.5F, 4.5F, 5, 0.5F};
		List<float[]> head = List.of(REFERENCE_HEAD, tuft);
		float[] crown = {-4.4F, 3.6F, -6.4F, 4.4F, 4.6F, 0.4F};
		float[] halter = {-4.4F, -3.4F, -6.4F, 4.4F, -2.6F, 0.4F};
		assertEquals(5, asList(AccessoryFit.target(head, REFERENCE_HEAD, List.of(crown))).get(4), 1.0E-4F);
		assertEquals(asList(REFERENCE_HEAD), asList(AccessoryFit.target(head, REFERENCE_HEAD, List.of(halter))));
	}

	/** Vosgienne: the root and the body pivots are both a pixel lower; the body must not move twice. */
	@Test
	void childBoneDoesNotRepeatItsParentShift() {
		float rootShift = AccessoryFit.pivotShift(12.4F, 13.4F, 0);
		assertEquals(-1, rootShift, 1.0E-4F);
		assertEquals(0, AccessoryFit.pivotShift(18, 19, rootShift), 1.0E-4F);
		// Black Angus: only the head pivot moved forward.
		assertEquals(-1, AccessoryFit.pivotShift(-12, -11, 0), 1.0E-4F);
	}

	private static List<Float> asList(@Nullable float... box) {
		assertNotNull(box);
		List<Float> values = new ArrayList<>();
		for (float value : box) {
			values.add(value);
		}
		return values;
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
	 * cubes): otherwise that accessory is not fitted on the breed and clips into its body or floats above it. Once
	 * fitted, the accessory must also wrap every layer of that body part it touches (skin, coat, tuft), or that layer
	 * shows through it.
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
					List<float[]> breedCubes = breed.getOrDefault(bone.getKey(), List.of());
					for (float[] cube : bone.getValue()) {
						int matched = AccessoryFit.nearest(referenceCubes, cube);
						if (cube[6] <= 0) {
							continue;
						}
						List<float[]> group = new ArrayList<>();
						for (float[] other : bone.getValue()) {
							if (AccessoryFit.nearest(referenceCubes, other) == matched) {
								group.add(other);
							}
						}
						float[] target = matched < 0 ? null : AccessoryFit.target(breedCubes, referenceCubes.get(matched), group);
						String where = accessoryFile.getFileName() + " (" + bone.getKey() + ") on " + breedFile.getFileName();
						if (target == null) {
							errors.add(where + ": no matching cube");
						} else if (!wrapsEveryLayer(cube, referenceCubes.get(matched), target, breedCubes)) {
							errors.add(where + ": a layer of the body shows through");
						}
					}
				}
			}
		}
		return errors;
	}

	/**
	 * On each axis where the accessory cube wraps its reference cube, the fitted cube must wrap every breed cube that
	 * lies mostly inside the same body part (a coat over the skin), checked independently of {@code target}.
	 */
	private static boolean wrapsEveryLayer(float[] cube, float[] reference, float[] target, List<float[]> breedCubes) {
		float[] fitted = new float[6];
		for (int i = 0; i < 6; i++) {
			fitted[i] = AccessoryFit.map(reference, target, i % 3, cube[i]);
		}
		int part = AccessoryFit.counterpart(breedCubes, reference);
		for (float[] layer : breedCubes) {
			if (!isLayerOf(layer, breedCubes.get(part)) || !touches(fitted, layer)) {
				continue;
			}
			for (int axis = 0; axis < 3; axis++) {
				boolean wraps = cube[axis] <= reference[axis] && cube[axis + 3] >= reference[axis + 3];
				if (wraps && (fitted[axis] > layer[axis] + 1.0E-3F || fitted[axis + 3] < layer[axis + 3] - 1.0E-3F)) {
					return false;
				}
			}
		}
		return true;
	}

	private static boolean touches(float[] a, float... b) {
		for (int axis = 0; axis < 3; axis++) {
			if (Math.min(a[axis + 3], b[axis + 3]) - Math.max(a[axis], b[axis]) <= 1.0E-3F) {
				return false;
			}
		}
		return true;
	}

	/**
	 * A solid cube centered inside {@code part} (a tuft) or holding the center of {@code part} (a coat of any thickness).
	 * Deliberately not the rule of {@link AccessoryFit}, so this check does not just repeat it.
	 */
	private static boolean isLayerOf(float[] layer, float... part) {
		boolean layerCenterInside = true;
		boolean holdsPartCenter = true;
		for (int axis = 0; axis < 3; axis++) {
			if (layer[axis + 3] - layer[axis] <= 0) {
				return false;
			}
			float layerCenter = (layer[axis] + layer[axis + 3]) / 2;
			float partCenter = (part[axis] + part[axis + 3]) / 2;
			layerCenterInside &= layerCenter > part[axis] && layerCenter < part[axis + 3];
			holdsPartCenter &= partCenter > layer[axis] && partCenter < layer[axis + 3];
		}
		return layerCenterInside || holdsPartCenter;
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
