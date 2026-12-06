package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.function.Supplier;

/**
 * Mod particle types. Their textures are listed in {@code assets/livestockcraft/particles/}, and their client
 * providers are registered by {@code LivestockCraftClient}.
 */
public final class ModParticles {

	/** A "Z" rising above the head of a sleeping bovine. */
	public static final Supplier<SimpleParticleType> SLEEP_ZZZ = LivestockCraft.xplat().register(
		// Subclassed: the constructor is protected in vanilla, made public by NeoForge only.
		BuiltInRegistries.PARTICLE_TYPE, "sleep_zzz", () -> new SimpleParticleType(false) { });

	private ModParticles() {
	}

	/** Loads this class, which registers its particle types. */
	public static void init() {
		// Registration happens in the static initializers above.
	}
}
