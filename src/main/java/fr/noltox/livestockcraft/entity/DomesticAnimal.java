package fr.noltox.livestockcraft.entity;

import fr.noltox.livestockcraft.domestication.Climate;
import fr.noltox.livestockcraft.domestication.DomesticationMath;
import fr.noltox.livestockcraft.registry.ModParticles;
import fr.noltox.livestockcraft.registry.ModTags;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;
import java.util.List;

/**
 * What every LivestockCraft species shares: taming, the domestication rate and its stage, fleeing, sleeping at night and
 * resting in the rain, with their animations and particles. One entity type covers every breed of a species.
 */
public abstract class DomesticAnimal extends Animal implements GeoEntity {

	private static final EntityDataAccessor<Boolean> DATA_TAMED =
		SynchedEntityData.defineId(DomesticAnimal.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> DATA_RATE =
		SynchedEntityData.defineId(DomesticAnimal.class, EntityDataSerializers.INT);
	/** Derived from the rate on the server and synced to clients. */
	private static final EntityDataAccessor<Integer> DATA_STAGE =
		SynchedEntityData.defineId(DomesticAnimal.class, EntityDataSerializers.INT);
	/** Climate id. */
	private static final EntityDataAccessor<String> DATA_CLIMATE =
		SynchedEntityData.defineId(DomesticAnimal.class, EntityDataSerializers.STRING);
	/** True while the animal moves in a hurry, so clients play the run animation instead of the walk. */
	private static final EntityDataAccessor<Boolean> DATA_RUNNING =
		SynchedEntityData.defineId(DomesticAnimal.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DATA_ASLEEP =
		SynchedEntityData.defineId(DomesticAnimal.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DATA_RESTING_IN_RAIN =
		SynchedEntityData.defineId(DomesticAnimal.class, EntityDataSerializers.BOOLEAN);

	protected static final String TAG_TAMED = "Tamed";
	protected static final String TAG_RATE = "DomesticationRate";
	protected static final String TAG_CLIMATE = "Climate";
	/** Ticks left before a woken animal may sleep again, so a reload does not put it back to bed at once. */
	private static final String TAG_AWAKE = "AwakeTicks";

	private static final int STANDING = 0;
	private static final int SLEEPING = 1;
	private static final int RESTING_IN_RAIN = 2;

	/** Lies down, then breathes slowly until woken up. */
	private static final RawAnimation SLEEP = RawAnimation.begin().thenPlay("misc.sleep_start").thenLoop("misc.sleep_loop");
	private static final RawAnimation STAND_UP = RawAnimation.begin().thenPlay("misc.sleep_stop");
	/** Transition length of the movement controller, also used to fade the head look in and out of an animation. */
	protected static final int MOVEMENT_TRANSITION_TICKS = 10;
	/** How long an animal flees after being hurt: 8 s, against 2 s plus the current flight for a vanilla one. */
	private static final int PANIC_TICKS = 160;
	/**
	 * One chance in this many, per tick, to fall asleep once it is night: about 2 min on average, so a herd lies down
	 * one by one through the evening rather than all at nightfall.
	 */
	private static final int SLEEP_CHANCE = 2400;
	/** How long an animal stays awake after being woken up at night: 60 s. */
	private static final int WAKE_TICKS = 1200;
	/** Length of misc.sleep_stop (0.6 s): a woken animal stays still while it gets up. */
	protected int standUpDuration() {
		return 12;
	}
	/** Ticks from falling asleep to the first misc.sleep_loop: the movement transition, then misc.sleep_start. */
	private static final int SLEEP_LOOP_START_TICKS = MOVEMENT_TRANSITION_TICKS + 12;
	/** Sleep tick at which the body touches the ground in misc.sleep_start (0.375 s, after the transition). */
	private static final int LIE_DOWN_DUST_TICK = MOVEMENT_TRANSITION_TICKS + 8;
	/** Part of a breath at which the animal breathes out: the loop rises until halfway, then sinks back. */
	private static final float EXHALE_PHASE = 0.75F;
	/** One chance in this many for a breath to be heard, so a sleeping herd does not breathe in chorus. */
	private static final int BREATH_SOUND_CHANCE = 2;
	private static final float BREATH_VOLUME = 0.3F;

	private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
	/** {@link #DATA_CLIMATE}, resolved once when it changes. */
	private Climate climate = Climate.TEMPERATE;
	/** Client only: 0 when the head follows the look direction, 1 when it follows its animation only. */
	private float headBlend;
	private float headBlendO;
	/** Server only: true while the panic goal runs. */
	private boolean panicking;
	/** Server only: game time until which a woken animal stays awake. */
	private long awakeUntil;
	/**
	 * Server only: game time until which a hurt animal keeps fleeing. Game time, unlike {@code tickCount} that
	 * restarts at 0 when the entity is loaded again, cannot make a reloaded animal flee for minutes.
	 */
	private long panicUntil;
	/** Client only: ticks left of the stand-up animation. */
	private int standUpTicks;
	/** Client only: posture before the last synced update, for animation transitions. */
	private int clientLyingState;
	/** Client only: whether the stand-up animation starts from sleep. */
	private boolean standingUpFromSleep;
	/** Client only: ticks since this animal lay down. */
	private int lyingTicks;
	/** Client only: value of {@link #lyingTicks} at the next breath out. */
	private float nextBreathTick;

	protected DomesticAnimal(EntityType<? extends DomesticAnimal> type, Level level) {
		super(type, level);
	}

	// --- What a species defines ---

	/** Rate at which each stage of the species starts, from 0. */
	protected abstract List<Integer> stageThresholds();

	/** Localized breed name at the current stage, used as the default name and in the passport. */
	public abstract Component getBreedName();

	/** Length of one breath, one misc.sleep_loop, in ticks. */
	protected abstract float breathTicks();

	/** The breath of a sleeping animal, played on the client. */
	protected abstract SoundEvent getSleepSound();

	/** Where the "Z" of a sleeping animal appears: above its head, in blocks ahead of its position. */
	protected abstract double zzzForward();

	/** Height of the "Z" above the position. */
	protected abstract double zzzUp();

	/** Dust particles raised by the body when lying down or getting up. */
	protected abstract int bodyDustCount();

	/** The animation of an animal that stands still, awake. */
	protected RawAnimation standingAnimation() {
		return DefaultAnimations.IDLE;
	}

	/** An animation that replaces all the movement ones, or {@code null}. */
	@Nullable
	protected RawAnimation overridingAnimation() {
		return null;
	}

	/** Client only: whether the head follows its animation instead of the look direction. */
	protected boolean isHeadAnimated() {
		return isLyingDown() || standUpTicks > 0;
	}

	/** Server only: whether something else than its goals controls the animal, so it neither rests, sleeps nor flees. */
	protected boolean isControlled() {
		return false;
	}

	/** Server only: whether something close by keeps the animal from sleeping. Checked every 10 ticks of its sleep. */
	protected boolean isDisturbed() {
		return false;
	}

	/** Server only: whether a hurt animal may run away. */
	protected boolean canFlee() {
		return !isControlled();
	}

	/** Server only: whether clients should see the animal run rather than walk. */
	protected boolean isInHurry() {
		return playing || isPanicking();
	}
	private boolean playing;
	final void setPlaying(boolean playing) {
		this.playing = playing;
	}

	// --- Goals ---

	protected final Goal fleeGoal(double speed) {
		return new FleeGoal(speed);
	}

	protected final Goal sleepGoal() {
		return new SleepGoal(this, SLEEP_CHANCE, standUpDuration());
	}

	protected final Goal rainShelterGoal() {
		return new RainShelterGoal(this, standUpDuration());
	}

	/**
	 * The vanilla goal sets no flags, so it would run along any other goal: a sleeping baby would slide after its
	 * parent, and a playing one would be pulled back to it. With MOVE, the sleep interrupts it and a goal of the same
	 * priority cannot be interrupted by it, nor interrupt it.
	 */
	protected final Goal followParentGoal(double speed) {
		FollowParentGoal goal = new FollowParentGoal(this, speed) {
			private static final int SEARCH_INTERVAL = 10;
			private int nextSearch;

			@Override
			public boolean canUse() {
				// Vanilla scans nearby animals even when the baby is already beside its parent.
				if (!isBaby() || tickCount < nextSearch) {
					return false;
				}
				nextSearch = tickCount + SEARCH_INTERVAL;
				return super.canUse();
			}
		};
		goal.setFlags(EnumSet.of(Goal.Flag.MOVE));
		return goal;
	}

	private final class FleeGoal extends PanicGoal {

		FleeGoal(double speed) {
			super(DomesticAnimal.this, speed);
		}

		@Override
		public boolean canUse() {
			return canFlee() && super.canUse();
		}

		@Override
		public boolean canContinueToUse() {
			return canFlee() && super.canContinueToUse();
		}

		// Vanilla panics 2 s after the last hit: keep fleeing a little longer.
		@Override
		protected boolean shouldPanic() {
			return super.shouldPanic() || level().getGameTime() < panicUntil;
		}

		@Override
		public void start() {
			super.start();
			panicking = true;
		}

		@Override
		public void stop() {
			super.stop();
			panicking = false;
			if (!canFlee()) {
				getNavigation().stop();
			}
		}
	}

	// --- Ticking ---

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_TAMED, false);
		builder.define(DATA_RATE, DomesticationMath.MIN_RATE);
		builder.define(DATA_STAGE, 0);
		builder.define(DATA_CLIMATE, Climate.TEMPERATE.id());
		builder.define(DATA_RUNNING, false);
		builder.define(DATA_ASLEEP, false);
		builder.define(DATA_RESTING_IN_RAIN, false);
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		// Goals only run on the server: tell clients when to use the run animation. Sent only when it changes.
		entityData.set(DATA_RUNNING, isInHurry());
	}

	/** Same result as vanilla, which scans every goal on each call; this runs every tick, so a flag is cheaper. */
	@Override
	public boolean isPanicking() {
		return panicking;
	}

	/** Forgets the last hit, so a hurt animal stops fleeing. */
	protected final void calmDown() {
		panicUntil = 0;
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide) {
			if (standUpTicks > 0) {
				if (standUpTicks == standUpDuration()) {
					raiseBodyDust();
				}
				standUpTicks--;
			}
			updateHeadBlend();
			if (isLyingDown()) {
				lyingTicks++;
				if (isAsleep()) {
					tickSleepBreath();
				}
				if (lyingTicks == LIE_DOWN_DUST_TICK) {
					raiseBodyDust();
				}
			}
		}
	}

	/**
	 * Wakes this animal up when hurt, so it does not lie down again as soon as the danger is gone, and keeps it fleeing
	 * for {@link #PANIC_TICKS} after any hit that makes a vanilla animal panic.
	 */
	@Override
	public boolean hurt(DamageSource source, float amount) {
		boolean hurt = super.hurt(source, amount);
		if (hurt && !level().isClientSide) {
			wakeUp();
			if (source.is(DamageTypeTags.PANIC_CAUSES)) {
				panicUntil = level().getGameTime() + PANIC_TICKS;
			}
		}
		return hurt;
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
		super.onSyncedDataUpdated(key);
		if (DATA_CLIMATE.equals(key)) {
			climate = Climate.fromSaved(entityData.get(DATA_CLIMATE));
		}
		if (DATA_TAMED.equals(key) || DATA_STAGE.equals(key) || DATA_CLIMATE.equals(key)) {
			onDomesticationChanged();
		}
		if (level().isClientSide && (DATA_ASLEEP.equals(key) || DATA_RESTING_IN_RAIN.equals(key))) {
			int posture = isAsleep() ? SLEEPING : isRestingInRain() ? RESTING_IN_RAIN : STANDING;
			if (posture == clientLyingState) {
				return;
			}
			if (posture != STANDING) {
				if (clientLyingState == STANDING) {
					// Skip the lie-down timing when this client starts tracking an already resting animal.
					lyingTicks = tickCount == 0 ? SLEEP_LOOP_START_TICKS : 0;
				}
				standUpTicks = 0;
				if (posture == SLEEPING) {
					float period = breathTicks();
					float firstBreath = SLEEP_LOOP_START_TICKS + EXHALE_PHASE * period;
					nextBreathTick = firstBreath + Math.max(0, Mth.ceil((lyingTicks - firstBreath) / period)) * period;
				}
			} else {
				standingUpFromSleep = clientLyingState == SLEEPING;
				standUpTicks = standUpDuration();
			}
			clientLyingState = posture;
		}
	}

	/** Called on both sides when the taming or the stage changes, to drop what was derived from them. */
	protected void onDomesticationChanged() {
		// Nothing is derived by default.
	}

	/** Client side: fades the head look out while the head is animated, and back in afterwards. */
	private void updateHeadBlend() {
		headBlendO = headBlend;
		float step = 1.0F / MOVEMENT_TRANSITION_TICKS;
		headBlend = Mth.clamp(headBlend + (isHeadAnimated() ? step : -step), 0.0F, 1.0F);
	}

	/**
	 * Client only: how much the head look direction is disabled by an animation, from 0 (follows the look) to 1
	 * (follows the animation only). Fades with the movement controller's transition.
	 */
	public float getHeadBlend(float partialTick) {
		return Mth.lerp(partialTick, headBlendO, headBlend);
	}

	/** Client only: whether the eyes are closed, for the renderer. */
	public boolean areEyesClosed() {
		return SleepEyes.closed(isAsleep(), lyingTicks, standingUpFromSleep ? standUpTicks : 0, isRunning());
	}

	/** Client side, while asleep: breathes out once per misc.sleep_loop, when the body sinks back. */
	private void tickSleepBreath() {
		if (lyingTicks >= nextBreathTick) {
			nextBreathTick += breathTicks();
			breatheOut();
		}
	}

	/**
	 * Client side: a "Z" above the head, and now and then a deep breath. Both are cosmetic, so they are not sent by
	 * the server.
	 */
	private void breatheOut() {
		float yaw = yBodyRot * Mth.DEG_TO_RAD;
		level().addParticle(ModParticles.SLEEP_ZZZ.get(), getX() - Mth.sin(yaw) * zzzForward(), getY() + zzzUp(),
			getZ() + Mth.cos(yaw) * zzzForward(), 0.0, 0.0, 0.0);
		if (random.nextInt(BREATH_SOUND_CHANCE) == 0) {
			level().playLocalSound(getX(), getY(), getZ(), getSleepSound(), getSoundSource(), BREATH_VOLUME,
				getVoicePitch(), false);
		}
	}

	/** Client side: dust of the ground under the body, as the animal lies down or gets up. */
	protected final void raiseBodyDust() {
		BlockState ground = level().getBlockState(blockPosition().below());
		if (ground.isAir()) {
			return;
		}
		BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, ground);
		for (int i = 0; i < bodyDustCount(); i++) {
			level().addParticle(dust, getRandomX(1.0), getY() + 0.1, getRandomZ(1.0),
				random.nextGaussian() * 0.05, 0.1, random.nextGaussian() * 0.05);
		}
	}

	// --- Rest ---

	public boolean isAsleep() {
		return entityData.get(DATA_ASLEEP);
	}

	/** Set by {@link SleepGoal} on the server. */
	void setAsleep(boolean asleep) {
		entityData.set(DATA_ASLEEP, asleep);
	}

	boolean isRestingInRain() {
		return entityData.get(DATA_RESTING_IN_RAIN);
	}

	/** Set by {@link RainShelterGoal} on the server. */
	void setRestingInRain(boolean resting) {
		entityData.set(DATA_RESTING_IN_RAIN, resting);
	}

	protected final boolean isLyingDown() {
		return isAsleep() || isRestingInRain();
	}

	/** Whether an animal woken up at night must stay awake a little longer before sleeping again. */
	boolean isWakeCooldownActive() {
		return level().getGameTime() < awakeUntil;
	}

	/** Gets this animal up and keeps it awake for {@link #WAKE_TICKS}. Server side only. */
	protected final void wakeUp() {
		awakeUntil = level().getGameTime() + WAKE_TICKS;
		setAsleep(false);
		setRestingInRain(false);
	}

	/** A sleeping animal cannot be pushed by anything (entities skip it when pushing). */
	@Override
	public boolean isPushable() {
		return !isAsleep() && super.isPushable();
	}

	/** A sleeping animal does not push anything either. */
	@Override
	protected void pushEntities() {
		if (!isAsleep()) {
			super.pushEntities();
		}
	}

	/** A delayed path recomputation can restart navigation while a goal keeps this animal still. */
	public final void stopActiveNavigation() {
		if (!getNavigation().isDone()) {
			getNavigation().stop();
		}
	}

	/** The top occupied block, even when the bounding box ends exactly on a block boundary. */
	BlockPos headBlockPosition(BlockPos.MutableBlockPos scratch) {
		return scratch.set(getX(), Math.nextDown(getBoundingBox().maxY), getZ());
	}

	public boolean isRunning() {
		return entityData.get(DATA_RUNNING);
	}

	/**
	 * Kicks up the vanilla sprint particles (bits of the block under the feet) while running, like a sprinting
	 * player or horse. Checked on the client, where the particles are spawned, from the synced running flag.
	 */
	@Override
	public boolean canSpawnSprintParticle() {
		return isRunning() && walkAnimation.isMoving() && onGround() && !isInWater() && !isInLava() && isAlive();
	}

	// --- Domestication ---

	public boolean isTamed() {
		return entityData.get(DATA_TAMED);
	}

	public boolean isWild() {
		return !isTamed();
	}

	public void setTamed(boolean tamed) {
		entityData.set(DATA_TAMED, tamed);
	}

	public int getRate() {
		return entityData.get(DATA_RATE);
	}

	/** Sets the rate, clamped and rounded down to a whole step, and updates the stage. Server side only. */
	public void setRate(int rate) {
		int stored = DomesticationMath.quantizeDown(DomesticationMath.clampRate(rate), DomesticationMath.STEP);
		entityData.set(DATA_RATE, stored);
		entityData.set(DATA_STAGE, DomesticationMath.stageOf(stored, stageThresholds()));
	}

	public int getStage() {
		return entityData.get(DATA_STAGE);
	}

	/** Feeds {@code stack} to this wild animal, which makes it tamed and passive, at one step (5%). Server side only. */
	protected final void tame(Player player, InteractionHand hand, ItemStack stack) {
		usePlayerItem(player, hand, stack);
		setTamed(true);
		setRate(DomesticationMath.STEP);
		setTarget(null);
		navigation.stop();
		playSound(SoundEvents.GENERIC_EAT, 1.0F, 1.0F);
		level().broadcastEntityEvent(this, EntityEvent.TAMING_SUCCEEDED);
		// Not a TamableAnimal, so vanilla never fires the tame_animal criterion for us.
		if (player instanceof ServerPlayer serverPlayer) {
			CriteriaTriggers.TAME_ANIMAL.trigger(serverPlayer, this);
		}
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == EntityEvent.TAMING_SUCCEEDED) {
			for (int i = 0; i < 7; i++) {
				level().addParticle(ParticleTypes.HEART, getRandomX(1.0), getRandomY() + 0.5, getRandomZ(1.0),
					random.nextGaussian() * 0.02, random.nextGaussian() * 0.02, random.nextGaussian() * 0.02);
			}
		} else {
			super.handleEntityEvent(id);
		}
	}

	/**
	 * Reports the current breed as the type name when unnamed (and as the parenthesized type in HUD mods when renamed
	 * with a name tag), instead of always falling back to the name of the entity type.
	 */
	@Override
	protected Component getTypeName() {
		return getBreedName();
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putBoolean(TAG_TAMED, isTamed());
		tag.putInt(TAG_RATE, getRate());
		tag.putString(TAG_CLIMATE, climate.id());
		long awake = awakeUntil - level().getGameTime();
		if (awake > 0) {
			tag.putInt(TAG_AWAKE, (int) awake);
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		setTamed(tag.getBoolean(TAG_TAMED));
		// Only the rate is saved. Loading it also resolves the stage.
		setRate(tag.getInt(TAG_RATE));
		setClimate(Climate.fromSaved(tag.getString(TAG_CLIMATE)));
		awakeUntil = level().getGameTime() + Math.clamp(tag.getInt(TAG_AWAKE), 0, WAKE_TICKS);
	}

	// --- Climate ---

	public final Climate getClimate() {
		return climate;
	}

	public final void setClimate(Climate climate) {
		entityData.set(DATA_CLIMATE, climate.id());
	}

	/** Climate of an animal that spawns naturally in {@code biome}. */
	private static Climate climateOf(Holder<Biome> biome) {
		if (biome.is(ModTags.SPAWNS_COLD_BOVINES)) {
			return Climate.COLD;
		}
		return biome.is(ModTags.SPAWNS_WARM_BOVINES) ? Climate.WARM : Climate.TEMPERATE;
	}

	/** Only natural spawns take their climate from the biome. */
	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
		@Nullable SpawnGroupData spawnGroupData) {
		if (spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION) {
			setClimate(climateOf(level.getBiome(blockPosition())));
		}
		return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
	}

	/** Spawn rules of the vanilla farm animals, plus climate-specific ground. */
	public static boolean checkSpawnRules(EntityType<? extends Animal> type, LevelAccessor level, MobSpawnType spawnType,
		BlockPos pos, RandomSource random) {
		if (Animal.checkAnimalSpawnRules(type, level, spawnType, pos, random)) {
			return true;
		}
		if (!isBrightEnoughToSpawn(level, pos)) {
			return false;
		}
		var ground = level.getBlockState(pos.below());
		var biome = level.getBiome(pos);
		return (biome.is(ModTags.SPAWNS_COLD_BOVINES) && ground.is(ModTags.COLD_BOVINES_SPAWNABLE_ON))
			|| (biome.is(ModTags.SPAWNS_WARM_BOVINES) && ground.is(ModTags.WARM_BOVINES_SPAWNABLE_ON));
	}

	// --- GeckoLib ---

	/**
	 * Base movement: run, walk, sleep, stand up or stand still. 10 ticks blend the switches smoothly, except into the
	 * stand-up, which starts from the sleeping pose.
	 */
	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "movement", MOVEMENT_TRANSITION_TICKS, this::animateMovement));
	}

	protected boolean instantAction() {
		return false;
	}

	private PlayState animateMovement(AnimationState<DomesticAnimal> state) {
		boolean standingUp = !state.isMoving() && !isLyingDown() && standUpTicks > 0;
		// Between misc.sleep_start and misc.sleep_loop, GeckoLib transitions from the bone snapshots taken before
		// lying down, which snaps the animal up and lies it down again: no transition once the entry one is over.
		boolean lyingDown = isLyingDown() && lyingTicks >= MOVEMENT_TRANSITION_TICKS;
		state.getController().transitionLength(
			standingUp || lyingDown || instantAction() ? 0 : MOVEMENT_TRANSITION_TICKS);
		// Lying first: the speed left from walking, or a push, must not switch to the walk and restart
		// misc.sleep_start when it switches back.
		RawAnimation overriding = overridingAnimation();
		if (overriding != null) {
			return state.setAndContinue(overriding);
		}
		if (isLyingDown()) {
			return state.setAndContinue(SLEEP);
		}
		if (state.isMoving()) {
			return state.setAndContinue(isRunning() ? DefaultAnimations.RUN : DefaultAnimations.WALK);
		}
		return state.setAndContinue(standingUp ? STAND_UP : standingAnimation());
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return geoCache;
	}
}
