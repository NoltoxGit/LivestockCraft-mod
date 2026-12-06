package fr.noltox.livestockcraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

/** A "Z" that rises slowly above a sleeping bovine, sways a little, grows slightly and fades out. */
public class SleepZzzParticle extends TextureSheetParticle {

	/** 2 s. */
	private static final int LIFETIME = 40;
	private static final double RISE_SPEED = 0.015;
	/** Sideways sway, in blocks per tick at its peak. */
	private static final double SWAY = 0.006;
	/** Size gained over the particle's life: 30%. */
	private static final float GROWTH = 0.3F;
	/** Part of the life after which the particle fades out. */
	private static final float FADE_START = 0.6F;

	private final float baseSize;
	/** Random start of the sway, so two Zs never move together. */
	private final float swayPhase;

	SleepZzzParticle(ClientLevel level, double x, double y, double z) {
		super(level, x, y, z);
		this.lifetime = LIFETIME;
		this.gravity = 0.0F;
		this.friction = 1.0F;
		this.hasPhysics = false;
		this.xd = 0.0;
		this.yd = RISE_SPEED;
		this.zd = 0.0;
		this.baseSize = this.quadSize;
		this.swayPhase = this.random.nextFloat() * Mth.TWO_PI;
	}

	@Override
	public void tick() {
		super.tick();
		float progress = (float) age / lifetime;
		double sway = Mth.sin(swayPhase + age * 0.2F) * SWAY;
		xd = sway;
		zd = sway;
		alpha = progress < FADE_START ? 1.0F : 1.0F - (progress - FADE_START) / (1.0F - FADE_START);
	}

	@Override
	public float getQuadSize(float partialTick) {
		return baseSize * (1.0F + GROWTH * Mth.clamp((age + partialTick) / lifetime, 0.0F, 1.0F));
	}

	@Override
	public ParticleRenderType getRenderType() {
		return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
	}

	/** Builds the particle with the sprite listed in {@code particles/sleep_zzz.json}. */
	public static class Provider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprites;

		public Provider(SpriteSet sprites) {
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
			double xSpeed, double ySpeed, double zSpeed) {
			SleepZzzParticle particle = new SleepZzzParticle(level, x, y, z);
			particle.pickSprite(sprites);
			return particle;
		}
	}
}
