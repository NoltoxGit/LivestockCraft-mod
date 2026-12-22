package fr.noltox.livestockcraft.client.render.bovine;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.accessory.AccessorySlot;
import fr.noltox.livestockcraft.entity.bovine.BovineEntity;
import fr.noltox.livestockcraft.item.BovineAccessoryItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Renders equipped cosmetic accessories on top of a tamed adult bovine, copying bone transforms from the animated
 * bovine model so each accessory follows the head and body, and fitting its cubes to the breed's body shape.
 */
public class BovineAccessoryLayer extends GeoRenderLayer<BovineEntity> {

	/** The model accessories are drawn on, see docs/bovine-accessories.md. */
	private static final ResourceLocation REFERENCE_MODEL = LivestockCraft.id("geo/entity/bovine/aurochs_tame.geo.json");

	/**
	 * Original and fitted vertex positions of each accessory model, by model location. Static: a resource reload can
	 * rebuild this layer after GeckoLib rebaked and the old layer already fitted the new model, and a fresh map would
	 * then read the fitted vertices as the originals and fit them twice (a body accessory a pixel above the hump).
	 */
	private static final Map<ResourceLocation, Fit> FITS = new HashMap<>();

	public BovineAccessoryLayer(GeoRenderer<BovineEntity> renderer) {
		super(renderer);
	}

	@Override
	public void render(PoseStack poseStack, BovineEntity animatable, BakedGeoModel bakedModel,
		@Nullable RenderType renderType, MultiBufferSource bufferSource, @Nullable VertexConsumer buffer,
		float partialTick, int packedLight, int packedOverlay) {
		if (buffer == null || !animatable.canWearAccessories()) {
			return;
		}
		for (AccessorySlot slot : AccessorySlot.VALUES) {
			ItemStack stack = animatable.getAccessory(slot);
			if (stack.isEmpty() || !(stack.getItem() instanceof BovineAccessoryItem item)) {
				continue;
			}
			BakedGeoModel accessoryModel = GeckoLibCache.getBakedModels().get(item.modelLocation());
			if (accessoryModel == null) {
				continue;
			}
			syncModelBones(bakedModel, accessoryModel);
			fitVertices(item.modelLocation(), accessoryModel, bakedModel);
			RenderType accessoryType = RenderType.entityCutoutNoCull(item.textureLocation());
			getRenderer().reRender(accessoryModel, poseStack, bufferSource, animatable, accessoryType,
				bufferSource.getBuffer(accessoryType), partialTick, packedLight, packedOverlay, 0xFFFFFFFF);
		}
	}

	/** Copies the animated pose of each bone onto the accessory bone of the same name. */
	private static void syncModelBones(BakedGeoModel sourceModel, BakedGeoModel targetModel) {
		List<GeoBone> sourceRoots = sourceModel.topLevelBones();
		for (GeoBone targetRoot : targetModel.topLevelBones()) {
			syncBoneRecursive(sourceRoots, targetRoot, findBone(sourceRoots, targetRoot.getName()), 0, 0, 0);
		}
	}

	/**
	 * Breeds move whole bones by a pixel (Black Angus head, Vosgienne body): each accessory bone goes on the breed's
	 * pivot, minus the shift ({@code parentX/Y/Z}) its parent bone already applies. GeckoLib stores pivot X negated but
	 * applies position X negated too, hence the swapped X arguments.
	 */
	private static void syncBoneRecursive(List<GeoBone> sourceRoots, GeoBone targetBone, @Nullable GeoBone sourceBone,
		float parentX, float parentY, float parentZ) {
		float shiftX = 0;
		float shiftY = 0;
		float shiftZ = 0;
		if (sourceBone != null) {
			targetBone.updateRotation(sourceBone.getRotX(), sourceBone.getRotY(), sourceBone.getRotZ());
			shiftX = targetBone.getPivotX() - sourceBone.getPivotX();
			shiftY = sourceBone.getPivotY() - targetBone.getPivotY();
			shiftZ = sourceBone.getPivotZ() - targetBone.getPivotZ();
			targetBone.updatePosition(
				sourceBone.getPosX() + AccessoryFit.pivotShift(targetBone.getPivotX(), sourceBone.getPivotX(), parentX),
				sourceBone.getPosY() + AccessoryFit.pivotShift(sourceBone.getPivotY(), targetBone.getPivotY(), parentY),
				sourceBone.getPosZ() + AccessoryFit.pivotShift(sourceBone.getPivotZ(), targetBone.getPivotZ(), parentZ));
			targetBone.updateScale(sourceBone.getScaleX(), sourceBone.getScaleY(), sourceBone.getScaleZ());
		}
		boolean synced = sourceBone != null;
		float childX = AccessoryFit.shiftForChildren(synced, shiftX, parentX);
		float childY = AccessoryFit.shiftForChildren(synced, shiftY, parentY);
		float childZ = AccessoryFit.shiftForChildren(synced, shiftZ, parentZ);
		for (GeoBone child : targetBone.getChildBones()) {
			syncBoneRecursive(sourceRoots, child, findBone(sourceRoots, child.getName()), childX, childY, childZ);
		}
	}

	/**
	 * Reshapes the accessory onto the breed's body: each accessory cube follows the reference cube it was drawn on, moved
	 * and stretched like that cube's counterpart in the breed (e.g. the deeper chest of the Black Angus), grown over the
	 * coat or tuft it touches (see {@link AccessoryFit#target}). GeckoLib bakes
	 * the vertices once and shares them, so the fitted positions only need rewriting when the breed changes.
	 */
	// A reload bakes new model instances: identity is the point.
	@SuppressWarnings({"PMD.CompareObjectsWithEquals", "ReferenceEquality"})
	private static void fitVertices(ResourceLocation location, BakedGeoModel accessory, BakedGeoModel breed) {
		Fit fit = FITS.get(location);
		if (fit == null || fit.accessory != accessory) {
			// First use, or GeckoLib reloaded the model: its vertices are the original ones again.
			fit = new Fit(accessory);
			FITS.put(location, fit);
		}
		if (fit.appliedBreed == breed) {
			return;
		}
		float[] fitted = fit.fitted.get(breed);
		if (fitted == null) {
			fitted = fit.original.clone();
			BakedGeoModel reference = GeckoLibCache.getBakedModels().get(REFERENCE_MODEL);
			if (reference != null) {
				fitBones(accessory.topLevelBones(), reference, breed, fit.original, fitted, 0);
			}
			fit.fitted.put(breed, fitted);
		}
		writeVertices(accessory.topLevelBones(), fitted, 0);
		fit.appliedBreed = breed;
	}

	private static int fitBones(List<GeoBone> bones, BakedGeoModel reference, BakedGeoModel breed, float[] original,
		float[] fitted, int start) {
		int index = start;
		for (GeoBone bone : bones) {
			List<GeoCube> cubes = bone.getCubes();
			int[] starts = new int[cubes.size() + 1];
			starts[0] = index;
			for (int i = 0; i < cubes.size(); i++) {
				starts[i + 1] = starts[i] + vertexCount(cubes.get(i)) * 3;
			}
			GeoBone referenceBone = findBone(reference.topLevelBones(), bone.getName());
			GeoBone breedBone = findBone(breed.topLevelBones(), bone.getName());
			if (referenceBone != null && breedBone != null && !cubes.isEmpty()) {
				fitBone(bone, starts, boxes(referenceBone), boxes(breedBone), original, fitted);
			}
			index = fitBones(bone.getChildBones(), reference, breed, original, fitted, starts[cubes.size()]);
		}
		return index;
	}

	/**
	 * Fits the cubes of one accessory bone, cube {@code i} being the vertices {@code starts[i]} (inclusive) to
	 * {@code starts[i + 1]} (exclusive). The cubes drawn on the same reference cube share one target, so the accessory
	 * keeps its shape.
	 */
	private static void fitBone(GeoBone bone, int[] starts, List<float[]> referenceBoxes, List<float[]> breedBoxes,
		float[] original, float... fitted) {
		List<GeoCube> cubes = bone.getCubes();
		List<float[]> cubeBoxes = new ArrayList<>(cubes.size());
		int[] matched = new int[cubes.size()];
		for (int i = 0; i < cubes.size(); i++) {
			cubeBoxes.add(box(bone, original, starts[i], starts[i + 1]));
			matched[i] = AccessoryFit.nearest(referenceBoxes, cubeBoxes.get(i));
		}
		Map<Integer, float[]> targets = new HashMap<>();
		for (int i = 0; i < cubes.size(); i++) {
			int part = matched[i];
			if (part < 0) {
				continue;
			}
			float[] to = targets.computeIfAbsent(part, key -> {
				List<float[]> group = new ArrayList<>();
				for (int j = 0; j < matched.length; j++) {
					if (matched[j] == key) {
						group.add(cubeBoxes.get(j));
					}
				}
				float[] target = AccessoryFit.target(breedBoxes, referenceBoxes.get(key), group);
				// A missing counterpart is kept as an empty box, as computeIfAbsent does not store null.
				return target == null ? new float[0] : target;
			});
			if (to.length > 0) {
				fitCube(cubes.get(i), bone, cubeBoxes.get(i), referenceBoxes.get(part), to, original, fitted, starts[i],
					starts[i + 1]);
			}
		}
	}

	/** Box of the vertices {@code start} (inclusive) to {@code end} (exclusive), in pixels relative to the bone pivot. */
	private static float[] box(GeoBone bone, float[] original, int start, int end) {
		float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
		for (int i = start; i < end; i++) {
			int axis = (i - start) % 3;
			float value = original[i] * 16 - pivot(bone, axis);
			box[axis] = Math.min(box[axis], value);
			box[axis + 3] = Math.max(box[axis + 3], value);
		}
		return box;
	}

	/** Moves and stretches one accessory cube from the reference box {@code from} to the breed box {@code to}. */
	private static void fitCube(GeoCube cube, GeoBone bone, float[] box, float[] from, float[] to, float[] original,
		float[] fitted, int start, int end) {
		Vec3 rotation = cube.rotation();
		boolean rotated = AccessoryFit.isRotated(rotation.x, rotation.y, rotation.z);
		for (int i = start; i < end; i++) {
			int axis = (i - start) % 3;
			float pivot = pivot(bone, axis);
			float value = original[i] * 16 - pivot;
			if (rotated) {
				// shortcut: a rotated cube only moves with its center, since its rotation pivot is baked and cannot move;
				// the move is then rotated too, exact only along the rotation axis (the sash knots turn around Y).
				float center = (box[axis] + box[axis + 3]) / 2;
				value += AccessoryFit.map(from, to, axis, center) - center;
			} else {
				value = AccessoryFit.map(from, to, axis, value);
			}
			fitted[i] = (value + pivot) / 16;
		}
	}

	/** Boxes of the bone's cubes, in pixels relative to its pivot, like the vertex space GeckoLib renders in. */
	private static List<float[]> boxes(GeoBone bone) {
		List<float[]> boxes = new ArrayList<>();
		for (GeoCube cube : bone.getCubes()) {
			float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
			for (GeoQuad quad : cube.quads()) {
				if (quad == null) {
					continue;
				}
				for (GeoVertex vertex : quad.vertices()) {
					for (int axis = 0; axis < 3; axis++) {
						float value = vertex.position().get(axis) * 16 - pivot(bone, axis);
						box[axis] = Math.min(box[axis], value);
						box[axis + 3] = Math.max(box[axis + 3], value);
					}
				}
			}
			boxes.add(box);
		}
		return boxes;
	}

	private static float pivot(GeoBone bone, int axis) {
		return axis == 0 ? bone.getPivotX() : axis == 1 ? bone.getPivotY() : bone.getPivotZ();
	}

	private static int vertexCount(List<GeoBone> bones) {
		int count = 0;
		for (GeoBone bone : bones) {
			for (GeoCube cube : bone.getCubes()) {
				count += vertexCount(cube);
			}
			count += vertexCount(bone.getChildBones());
		}
		return count;
	}

	/** GeckoLib leaves a null quad for a face it skips (e.g. the sides of a flat cube). */
	private static int vertexCount(GeoCube cube) {
		int count = 0;
		for (GeoQuad quad : cube.quads()) {
			if (quad != null) {
				count += quad.vertices().length;
			}
		}
		return count;
	}

	private static int readVertices(List<GeoBone> bones, float[] values, int start) {
		int index = start;
		for (GeoBone bone : bones) {
			for (GeoCube cube : bone.getCubes()) {
				for (GeoQuad quad : cube.quads()) {
					if (quad != null) {
						for (GeoVertex vertex : quad.vertices()) {
							Vector3f position = vertex.position();
							values[index] = position.x;
							values[index + 1] = position.y;
							values[index + 2] = position.z;
							index += 3;
						}
					}
				}
			}
			index = readVertices(bone.getChildBones(), values, index);
		}
		return index;
	}

	private static int writeVertices(List<GeoBone> bones, float[] values, int start) {
		int index = start;
		for (GeoBone bone : bones) {
			for (GeoCube cube : bone.getCubes()) {
				for (GeoQuad quad : cube.quads()) {
					if (quad != null) {
						for (GeoVertex vertex : quad.vertices()) {
							vertex.position().set(values[index], values[index + 1], values[index + 2]);
							index += 3;
						}
					}
				}
			}
			index = writeVertices(bone.getChildBones(), values, index);
		}
		return index;
	}

	@Nullable
	private static GeoBone findBone(List<GeoBone> bones, String name) {
		for (GeoBone bone : bones) {
			if (bone.getName().equals(name)) {
				return bone;
			}
			GeoBone found = findBone(bone.getChildBones(), name);
			if (found != null) {
				return found;
			}
		}
		return null;
	}

	/** Vertex positions of one baked accessory model: the original ones and those fitted to each breed model. */
	private static final class Fit {
		private final BakedGeoModel accessory;
		private @Nullable BakedGeoModel appliedBreed;
		private final float[] original;
		@SuppressWarnings("PMD.LooseCoupling")
		private final IdentityHashMap<BakedGeoModel, float[]> fitted = new IdentityHashMap<>();

		private Fit(BakedGeoModel accessory) {
			this.accessory = accessory;
			this.original = new float[vertexCount(accessory.topLevelBones()) * 3];
			readVertices(accessory.topLevelBones(), original, 0);
		}
	}
}
