package fr.noltox.livestockcraft.client.render.bovine;

import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * Pure math that fits an accessory cube, drawn on the reference bovine, onto the matching cube of another breed. A box is
 * {@code {minX, minY, minZ, maxX, maxY, maxZ}} in pixels, relative to its bone pivot.
 */
final class AccessoryFit {

	/** Below this intersection over union, a breed cube is not the counterpart of a reference cube (e.g. horns). */
	static final float MIN_OVERLAP = 0.5F;

	private AccessoryFit() {
	}

	/** Index of the box nearest to the center of {@code box}, or -1 when {@code boxes} is empty. */
	static int nearest(List<float[]> boxes, float... box) {
		int best = -1;
		float bestDistance = Float.MAX_VALUE;
		for (int i = 0; i < boxes.size(); i++) {
			float[] other = boxes.get(i);
			float distance = 0;
			for (int axis = 0; axis < 3; axis++) {
				float center = (box[axis] + box[axis + 3]) / 2;
				float gap = Math.max(Math.max(other[axis] - center, center - other[axis + 3]), 0);
				distance += gap * gap;
			}
			if (distance < bestDistance) {
				best = i;
				bestDistance = distance;
			}
		}
		return best;
	}

	/** Index of the box overlapping {@code box} the most, or -1 when none reaches {@link #MIN_OVERLAP}. */
	static int counterpart(List<float[]> boxes, float... box) {
		int best = -1;
		float bestOverlap = MIN_OVERLAP;
		for (int i = 0; i < boxes.size(); i++) {
			float overlap = overlap(boxes.get(i), box);
			if (overlap >= bestOverlap) {
				best = i;
				bestOverlap = overlap;
			}
		}
		return best;
	}

	/**
	 * The breed box that {@code cubes}, the cubes of one accessory drawn on the {@code reference} box, are fitted to; null
	 * when the breed has no counterpart. It is the counterpart grown over every layer of the same body part that one of
	 * the fitted cubes touches, such as a coat over the skin or a tuft on the head, so the accessory sits on the outer
	 * surface whatever cubes a modeler stacks there. All the cubes share it, so the accessory never splits.
	 */
	// Null means no counterpart, like counterpart() returning -1.
	@SuppressWarnings("PMD.ReturnEmptyCollectionRatherThanNull")
	@Nullable
	static float[] target(List<float[]> boxes, float[] reference, List<float[]> cubes) {
		int part = counterpart(boxes, reference);
		if (part < 0) {
			return null;
		}
		float[] core = boxes.get(part);
		float[] envelope = core.clone();
		boolean grown = true;
		// Each pass only grows the envelope, so this ends after at most one pass per box.
		while (grown) {
			grown = false;
			for (float[] layer : boxes) {
				if (!contains(envelope, layer) && isLayerOf(layer, core) && touchesAny(reference, envelope, cubes, layer)) {
					for (int axis = 0; axis < 3; axis++) {
						envelope[axis] = Math.min(envelope[axis], layer[axis]);
						envelope[axis + 3] = Math.max(envelope[axis + 3], layer[axis + 3]);
					}
					grown = true;
				}
			}
		}
		return envelope;
	}

	/**
	 * Shift the children of a bone must take off. A bone the bovine does not have is not synced and does not move, so it
	 * passes down the shift of the bone above it.
	 */
	static float shiftForChildren(boolean synced, float shift, float parentShift) {
		return synced ? shift : parentShift;
	}

	/**
	 * Position, on one axis, that puts an accessory bone pivoted at {@code target} on the breed bone pivoted at
	 * {@code source}. The parent bone already moved by {@code parentShift} ({@code source - target} of the parent), so
	 * only the difference is added here.
	 */
	static float pivotShift(float source, float target, float parentShift) {
		return source - target - parentShift;
	}

	/** Moves {@code value} on {@code axis} (0 to 2) from box {@code from} to box {@code to}, stretching it with the box. */
	static float map(float[] from, float[] to, int axis, float value) {
		float size = from[axis + 3] - from[axis];
		// A flat face (e.g. a tail plane) has no size to stretch: keep its offset from the box start.
		float factor = size > 1.0E-4F ? (to[axis + 3] - to[axis]) / size : 1;
		return to[axis] + (value - from[axis]) * factor;
	}

	/** GeckoLib bakes an unrotated cube as (-0.0, -0.0, 0.0), which {@code Vec3.equals} tells apart from zero. */
	static boolean isRotated(double x, double y, double z) {
		return x != 0 || y != 0 || z != 0;
	}

	/**
	 * A solid box sharing at least half of its own volume with {@code part} (a tuft), or at least half of the volume of
	 * {@code part} (a coat around it, however thick).
	 */
	private static boolean isLayerOf(float[] layer, float... part) {
		float shared = 1;
		float volume = 1;
		float partVolume = 1;
		for (int axis = 0; axis < 3; axis++) {
			shared *= Math.max(0, Math.min(layer[axis + 3], part[axis + 3]) - Math.max(layer[axis], part[axis]));
			volume *= layer[axis + 3] - layer[axis];
			partVolume *= part[axis + 3] - part[axis];
		}
		return volume > 0 && shared > 0 && (shared >= volume / 2 || shared >= partVolume / 2);
	}

	private static boolean touchesAny(float[] reference, float[] envelope, List<float[]> cubes, float... layer) {
		for (float[] cube : cubes) {
			if (intersects(mapBox(reference, envelope, cube), layer)) {
				return true;
			}
		}
		return false;
	}

	private static boolean contains(float[] box, float... other) {
		for (int axis = 0; axis < 3; axis++) {
			if (other[axis] < box[axis] || other[axis + 3] > box[axis + 3]) {
				return false;
			}
		}
		return true;
	}

	private static boolean intersects(float[] a, float... b) {
		for (int axis = 0; axis < 3; axis++) {
			if (Math.min(a[axis + 3], b[axis + 3]) - Math.max(a[axis], b[axis]) <= 1.0E-4F) {
				return false;
			}
		}
		return true;
	}

	private static float[] mapBox(float[] from, float[] to, float... box) {
		float[] mapped = new float[6];
		for (int i = 0; i < 6; i++) {
			mapped[i] = map(from, to, i % 3, box[i]);
		}
		return mapped;
	}

	/** Intersection over union of two boxes; flat boxes use their face area. */
	private static float overlap(float[] a, float... b) {
		float intersection = 1;
		float volumeA = 1;
		float volumeB = 1;
		for (int axis = 0; axis < 3; axis++) {
			float sizeA = a[axis + 3] - a[axis];
			float sizeB = b[axis + 3] - b[axis];
			float shared = Math.min(a[axis + 3], b[axis + 3]) - Math.max(a[axis], b[axis]);
			if (shared < 0) {
				return 0;
			}
			if (sizeA > 0 || sizeB > 0) {
				intersection *= shared;
				volumeA *= sizeA;
				volumeB *= sizeB;
			}
		}
		float union = volumeA + volumeB - intersection;
		return union > 0 ? intersection / union : 1;
	}
}
