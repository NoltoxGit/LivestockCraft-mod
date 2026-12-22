package fr.noltox.livestockcraft.entity.bovine;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.accessory.AccessorySlot;
import fr.noltox.livestockcraft.accessory.BovineAccessories;
import fr.noltox.livestockcraft.domestication.bovine.BovineDomestication;
import fr.noltox.livestockcraft.domestication.bovine.BreedPath;
import fr.noltox.livestockcraft.domestication.bovine.BuiltinPathRegistry;
import fr.noltox.livestockcraft.domestication.Climate;
import fr.noltox.livestockcraft.domestication.DomesticationMath;
import fr.noltox.livestockcraft.domestication.bovine.Family;
import fr.noltox.livestockcraft.domestication.bovine.PathRegistry;
import fr.noltox.livestockcraft.entity.DomesticAnimal;
import fr.noltox.livestockcraft.menu.BovineInventoryMenu;
import fr.noltox.livestockcraft.registry.ModCriteria;
import fr.noltox.livestockcraft.registry.ModEntities;
import fr.noltox.livestockcraft.registry.ModItems;
import fr.noltox.livestockcraft.registry.ModSounds;
import fr.noltox.livestockcraft.registry.ModTags;
import fr.noltox.livestockcraft.rodeo.RodeoPrompt;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DefaultAnimations;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.BiConsumer;

/**
 * The LivestockCraft bovine. One entity type covers every breed: the wild Aurochs and all its domesticated
 * forms differ only by their synced domestication data.
 */
public class BovineEntity extends DomesticAnimal implements Shearable {

	private static final PathRegistry PATHS = BuiltinPathRegistry.INSTANCE;
	/** Cached breed names by skin id. The temperate Aurochs skins are absent: they use the entity name. */
	private static final Map<String, Component> BREED_NAMES = breedNames();

	/** Breed path id, empty when the animal has no path yet. */
	private static final EntityDataAccessor<String> DATA_PATH =
		SynchedEntityData.defineId(BovineEntity.class, EntityDataSerializers.STRING);
	/** Family id, empty when the animal has no family yet. */
	private static final EntityDataAccessor<String> DATA_FAMILY =
		SynchedEntityData.defineId(BovineEntity.class, EntityDataSerializers.STRING);
	private static final EntityDataAccessor<String> DATA_CLIMATE =
		SynchedEntityData.defineId(BovineEntity.class, EntityDataSerializers.STRING);
	private static final EntityDataAccessor<OptionalInt> DATA_LOCK =
		SynchedEntityData.defineId(BovineEntity.class, EntityDataSerializers.OPTIONAL_UNSIGNED_INT);
	private static final EntityDataAccessor<ItemStack> DATA_HEAD_ACCESSORY =
		SynchedEntityData.defineId(BovineEntity.class, EntityDataSerializers.ITEM_STACK);
	private static final EntityDataAccessor<ItemStack> DATA_BODY_ACCESSORY =
		SynchedEntityData.defineId(BovineEntity.class, EntityDataSerializers.ITEM_STACK);

	private static final String TAG_PATH = "BreedPath";
	private static final String TAG_FAMILY = "Family";
	private static final String TAG_EXCELLENCE_FEED = "ExcellenceBreedingFeed";
	private static final String TAG_CLIMATE = "Climate";
	private static final String TAG_LOCK = "LockedStage";
	private static final String TAG_MILK_READY_AT = "MilkReadyAt";
	private static final String TAG_ACCESSORIES = "Accessories";
	private static final String TAG_SLOT = "Slot";

	/** True while the graze goal runs on the server, so clients play the graze animation. */
	private static final EntityDataAccessor<Boolean> DATA_GRAZING =
		SynchedEntityData.defineId(BovineEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DATA_RODEO =
		SynchedEntityData.defineId(BovineEntity.class, EntityDataSerializers.BOOLEAN);
	/** True while the AI is frozen for a jukebox dance, so clients play the dance animation. */
	private static final EntityDataAccessor<Boolean> DATA_DANCING =
		SynchedEntityData.defineId(BovineEntity.class, EntityDataSerializers.BOOLEAN);
	/** The coat of a cold beef breed was shorn; it grows back when the bovine eats grass. */
	private static final EntityDataAccessor<Boolean> DATA_SHEARED =
		SynchedEntityData.defineId(BovineEntity.class, EntityDataSerializers.BOOLEAN);
	private static final String TAG_SHEARED = "Sheared";
	/** Data-driven wool drop of a shearing. */
	private static final ResourceKey<LootTable> SHEARING_LOOT =
		ResourceKey.create(Registries.LOOT_TABLE, LivestockCraft.id("shearing/bovine"));
	private static final EntityDataAccessor<Integer> DATA_BEST_RODEO_MS =
		SynchedEntityData.defineId(BovineEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<String> DATA_BEST_RODEO_PLAYER =
		SynchedEntityData.defineId(BovineEntity.class, EntityDataSerializers.STRING);
	private static final String TAG_BEST_RODEO_MS = "BestRodeoTimeMs";
	private static final String TAG_BEST_RODEO_PLAYER = "BestRodeoPlayer";

	/**
	 * Calf scale, against 0.5 for vanilla babies. Scales the hitbox (0.5 x 0.77) and, through GeckoLib, the calf model
	 * (21.6 px, so 0.74 block): a little larger than a vanilla calf.
	 */
	private static final float BABY_SCALE = 0.55F;
	/** An Excellence Pouch removes a quarter of the remaining growth time. */
	private static final int POUCH_GROWTH_DIVISOR = 4;
	private static final float ADULT_VOICE_PITCH = 0.75F;
	private static final float CALF_VOICE_PITCH = 0.9F;
	private static final String ACTION_CONTROLLER = "action";
	private static final String STRIKE_TRIGGER = "strike";
	private static final RawAnimation EAT = RawAnimation.begin().thenPlay("misc.eat");
	private static final RawAnimation RODEO = RawAnimation.begin().thenLoop("misc.rodeo");
	/** Prim'Holstein only, from {@code custom/prim_holstein_dance.animation.json}: dances by a playing jukebox, like a parrot. */
	private static final RawAnimation DANCE = RawAnimation.begin().thenLoop("misc.dance");
	/** Same reach as the vanilla parrot party. */
	private static final double JUKEBOX_REACH = 3.46;
	/** Players this close to a bovine that starts dancing get the advancement. */
	private static final double DANCE_AUDIENCE_REACH = 8.0;
	/** Length of misc.eat (4.5 s). */
	private static final int GRAZE_TICKS = 90;
	/** Tick of misc.eat at which the grass is eaten: 2 s in, while the head is down (0.7 s to 4.2 s). */
	private static final int GRAZE_BITE_TICK = 40;
	/** One chance in this many, per tick, to start grazing on grass while idle: about once every 30 s. */
	private static final int GRAZE_CHANCE = 600;
	/** Length of one play session of a calf: 5 s. */
	private static final int PLAY_TICKS = 100;
	/** One chance in this many, per tick, for an idle calf to start playing: about once every 40 s. */
	private static final int PLAY_CHANCE = 800;
	/** Speed modifier of a bovine driven by a rider: faster than a panic, to keep up with a horse. */
	private static final double HERD_SPEED = 3.0;
	/** Length of one breath, one misc.sleep_loop: 6.58 s for an adult. */
	private static final float ADULT_BREATH_TICKS = 131.6F;
	/** Length of one breath of a calf: 3.38 s. */
	private static final float CALF_BREATH_TICKS = 67.6F;
	/** Ticks of a graze during which the head is down and chews (misc.eat, 0.7 s to 4.2 s, after the transition). */
	private static final int GRAZE_CHEW_START = 20;
	private static final int GRAZE_CHEW_END = 80;
	/** One mouthful of crumbs every this many ticks while chewing. */
	private static final int GRAZE_CHEW_INTERVAL = 8;
	/** Muzzle of a grazing adult, near the ground, in blocks ahead of and above its position. */
	private static final double ADULT_GRAZE_FORWARD = 1.0;
	private static final double ADULT_GRAZE_UP = 0.3;
	/** Muzzle of a grazing calf, model scale included. */
	private static final double CALF_GRAZE_FORWARD = 0.45;
	private static final double CALF_GRAZE_UP = 0.15;
	/** Muzzle of a standing adult, where a fed food crumbles. */
	private static final double ADULT_MOUTH_FORWARD = 1.2;
	private static final double ADULT_MOUTH_UP = 1.1;
	/** Muzzle of a standing calf, model scale included. */
	private static final double CALF_MOUTH_FORWARD = 0.5;
	private static final double CALF_MOUTH_UP = 0.45;
	private static final int BODY_DUST_COUNT = 8;
	/** Where the "Z" of a sleeping adult appears: above its head, in blocks ahead of and above its position. */
	private static final double ADULT_ZZZ_FORWARD = 0.9;
	private static final double ADULT_ZZZ_UP = 1.0;
	/** Above the head of a sleeping calf, model scale included. */
	private static final double CALF_ZZZ_FORWARD = 0.35;
	private static final double CALF_ZZZ_UP = 0.55;
	/** Where the notes of a dancing bovine appear: above its head, which misc.dance rears up to about 2.1 blocks. */
	private static final double DANCE_NOTE_FORWARD = 0.45;
	private static final double DANCE_NOTE_UP = 2.6;

	/** Server-authoritative accessory slots; synced to clients through {@code DATA_*_ACCESSORY}. */
	private final SimpleContainer accessories = createAccessoryContainer();
	/** Server only: the food that started the current love period was an Excellence Pouch. */
	private boolean excellenceBreedingFeed;
	/** Server only: true while {@link CalfPlayGoal} runs. */
	private boolean playing;
	/** Server only: true while {@link HerdGoal} runs. */
	private boolean herded;
	/** Server only: game time when this bovine can be milked again. */
	private long milkReadyAt;
	/** Skin id cache for rendering and names, cleared when a field it depends on changes. */
	private String skinId = "";
	/** Server only: hears jukeboxes start and stop, as the allay. */
	private final DynamicGameEventListener<JukeboxListener> jukeboxListener =
		new DynamicGameEventListener<>(new JukeboxListener());
	/** Server only: the jukebox this bovine dances to. */
	private BlockPos jukebox = BlockPos.ZERO;
	/** Client only: ticks since this bovine started grazing, 0 when it does not graze. */
	private int grazeTicks;
	/** Server only: the rodeo ride, if any. */
	private final BovineRodeoRide rodeo = new BovineRodeoRide(this);
	/** Server only: goal registered during {@link #registerGoals} (before subclass field initializers). */
	private @Nullable RodeoGoal rodeoGoal;

	public BovineEntity(EntityType<? extends BovineEntity> type, Level level) {
		super(type, level);
	}

	/** Vanilla cow attributes, plus the damage of a wild bovine's charge: 4 = 2 hearts on normal difficulty. */
	public static AttributeSupplier.Builder createAttributes() {
		return Cow.createAttributes().add(Attributes.ATTACK_DAMAGE, 4.0);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		rodeoGoal = new RodeoGoal(this);
		goalSelector.addGoal(0, rodeoGoal);
		// Wild adults charge whoever hurt them; tamed bovines and calves flee like a vanilla cow.
		goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.5, true) {
			@Override
			public boolean canUse() {
				return canFightBack() && super.canUse();
			}
		});
		// A wild adult also flees when it has no one to charge: attacker in creative, player on Peaceful or Easy, fire.
		goalSelector.addGoal(1, fleeGoal(2.0));
		targetSelector.addGoal(1, new HurtByTargetGoal(this) {
			@Override
			public boolean canUse() {
				return canFightBack() && super.canUse();
			}
		});
		goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		// Above tempting, seeking shelter, following and grazing. Rain wakes a bovine up if it is exposed.
		goalSelector.addGoal(2, sleepGoal());
		// Same priority as breeding, so a rider does not break up a pair in love. A sleeping bovine is woken up by
		// SleepGoal itself, then gets up before running.
		goalSelector.addGoal(2, new HerdGoal(this, HERD_SPEED));
		goalSelector.addGoal(3, new TemptGoal(this, 1.25, stack -> stack.is(ItemTags.COW_FOOD), false));
		goalSelector.addGoal(4, rainShelterGoal());
		goalSelector.addGoal(5, followParentGoal(1.25));
		goalSelector.addGoal(5, new CalfPlayGoal(this, 2.0, PLAY_TICKS, PLAY_CHANCE));
		goalSelector.addGoal(6, new GrazeGoal(this, GRAZE_TICKS, GRAZE_BITE_TICK, GRAZE_CHANCE));
		goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0));
		goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0F));
		goalSelector.addGoal(9, new RandomLookAroundGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_PATH, "");
		builder.define(DATA_FAMILY, "");
		builder.define(DATA_CLIMATE, Climate.TEMPERATE.id());
		builder.define(DATA_LOCK, OptionalInt.empty());
		builder.define(DATA_GRAZING, false);
		builder.define(DATA_RODEO, false);
		builder.define(DATA_DANCING, false);
		builder.define(DATA_SHEARED, false);
		builder.define(DATA_BEST_RODEO_MS, 0);
		builder.define(DATA_BEST_RODEO_PLAYER, "");
		builder.define(DATA_HEAD_ACCESSORY, ItemStack.EMPTY);
		builder.define(DATA_BODY_ACCESSORY, ItemStack.EMPTY);
	}

	/** Only wild adults fight back: taming makes the bovine passive, and calves always flee. */
	private boolean canFightBack() {
		return !isInRodeo() && isWild() && !isBaby();
	}

	/**
	 * Vanilla only spares players on Peaceful: a bovine also spares them on Easy. The target goal checks this every
	 * tick, so a charge against a player stops as soon as the difficulty drops below Normal.
	 */
	@Override
	public boolean canAttack(LivingEntity target) {
		return !(target instanceof Player && level().getDifficulty().getId() < Difficulty.NORMAL.getId())
			&& super.canAttack(target);
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		rodeo.tick();
		// As the allay, once a second: stop when pushed out of reach, the jukebox is broken, or it can no longer dance.
		if (isDancing() && tickCount % SharedConstants.TICKS_PER_SECOND == 0
			&& (!jukebox.closerToCenterThan(position(), JUKEBOX_REACH) || !level().getBlockState(jukebox).is(Blocks.JUKEBOX)
				|| !canDance())) {
			entityData.set(DATA_DANCING, false);
		}
	}

	@Override
	protected boolean isInHurry() {
		return !isInRodeo() && (super.isInHurry() || getTarget() != null || playing || herded);
	}

	@Override
	protected boolean isControlled() {
		return isInRodeo();
	}

	/** A rider driving the herd. */
	@Override
	protected boolean isDisturbed() {
		return HerdGoal.findMount(this).isPresent();
	}

	@Override
	protected boolean canFlee() {
		return super.canFlee() && (!canFightBack() || getTarget() == null);
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		boolean hit = super.doHurtTarget(target);
		if (hit && level() instanceof ServerLevel server) {
			// Sent by GeckoLib to the clients tracking this bovine.
			triggerAnim(ACTION_CONTROLLER, STRIKE_TRIGGER);
			server.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.5), target.getZ(),
				10, 0.25, 0.25, 0.25, 0.1);
		}
		return hit;
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide) {
			tickGrazeCrumbs();
			if (isInRodeo() && onGround() && tickCount % 6 == 0) {
				raiseBodyDust();
			}
			if (isDancing() && tickCount % SharedConstants.TICKS_PER_SECOND == 0) {
				// As the jukebox: one note a second, whose x speed is the note color.
				float yaw = yBodyRot * Mth.DEG_TO_RAD;
				level().addParticle(ParticleTypes.NOTE, getX() - Mth.sin(yaw) * DANCE_NOTE_FORWARD, getY() + DANCE_NOTE_UP,
					getZ() + Mth.cos(yaw) * DANCE_NOTE_FORWARD, random.nextInt(4) / 24.0, 0.0, 0.0);
			}
		} else if (isInRodeo() && isNoAi()) {
			// NoAI stops customServerAiStep, including the ride timer and dismount checks.
			rodeo.cancel(true);
		}
	}

	@Override
	public void updateDynamicGameEventListener(BiConsumer<DynamicGameEventListener<?>, ServerLevel> consumer) {
		if (level() instanceof ServerLevel server) {
			consumer.accept(jukeboxListener, server);
		}
	}

	/** Server side, as the allay: starts dancing on a jukebox in reach, stops when that jukebox stops. */
	private void setJukeboxPlaying(BlockPos pos, boolean playing) {
		if (playing) {
			if (!isDancing() && canDance() && pos.closerToCenterThan(position(), JUKEBOX_REACH)) {
				jukebox = pos;
				entityData.set(DATA_DANCING, true);
				getNavigation().stop();
				// Once per dance, so the player search stays cheap.
				for (ServerPlayer player : level().getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(DANCE_AUDIENCE_REACH))) {
					ModCriteria.BOVINE_DANCE.get().trigger(player);
				}
			}
		} else if (pos.equals(jukebox)) {
			entityData.set(DATA_DANCING, false);
		}
	}

	/** Only an adult Prim'Holstein dances, never while lying down or in a rodeo. */
	private boolean canDance() {
		return !isBaby() && isTamed() && isPrimHolsteinLine() && getStage() == BovineDomestication.BLACK_ANGUS_STAGE
			&& !isLyingDown() && !isInRodeo();
	}

	public boolean isDancing() {
		return entityData.get(DATA_DANCING);
	}

	/** As a ridden mob: a dancing bovine stands still, so no goal may move it, turn its head or make it jump. */
	@Override
	protected void updateControlFlags() {
		super.updateControlFlags();
		if (isDancing()) {
			goalSelector.setControlFlag(Goal.Flag.MOVE, false);
			goalSelector.setControlFlag(Goal.Flag.LOOK, false);
			goalSelector.setControlFlag(Goal.Flag.JUMP, false);
		}
	}

	/** A hit also stops a dance, so the bovine can flee. */
	@Override
	public boolean hurt(DamageSource source, float amount) {
		boolean hurt = super.hurt(source, amount);
		if (hurt && !level().isClientSide) {
			entityData.set(DATA_DANCING, false);
		}
		return hurt;
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
		super.onSyncedDataUpdated(key);
		if (DATA_PATH.equals(key) || DATA_CLIMATE.equals(key)) {
			skinId = "";
		}
	}

	@Override
	protected void onDomesticationChanged() {
		skinId = "";
	}

	@Override
	protected boolean isHeadAnimated() {
		return super.isHeadAnimated() || isGrazing() || isInRodeo() || isDancing();
	}

	@Override
	protected float breathTicks() {
		return isBaby() ? CALF_BREATH_TICKS : ADULT_BREATH_TICKS;
	}

	@Override
	protected SoundEvent getSleepSound() {
		return ModSounds.BOVINE_SLEEP.get();
	}

	@Override
	protected double zzzForward() {
		return isBaby() ? CALF_ZZZ_FORWARD : ADULT_ZZZ_FORWARD;
	}

	@Override
	protected double zzzUp() {
		return isBaby() ? CALF_ZZZ_UP : ADULT_ZZZ_UP;
	}

	@Override
	protected int bodyDustCount() {
		return BODY_DUST_COUNT;
	}

	/** Client side, while grazing: crumbs of the eaten block fall from the muzzle as the bovine chews. */
	private void tickGrazeCrumbs() {
		grazeTicks = isGrazing() ? grazeTicks + 1 : 0;
		if (grazeTicks < GRAZE_CHEW_START || grazeTicks > GRAZE_CHEW_END || grazeTicks % GRAZE_CHEW_INTERVAL != 0) {
			return;
		}
		BlockState ground = level().getBlockState(blockPosition().below());
		if (ground.isAir()) {
			return;
		}
		spawnAtMuzzle(new BlockParticleOption(ParticleTypes.BLOCK, ground), 2, yBodyRot,
			isBaby() ? CALF_GRAZE_FORWARD : ADULT_GRAZE_FORWARD, isBaby() ? CALF_GRAZE_UP : ADULT_GRAZE_UP);
	}

	/** Client side: {@code count} particles at the muzzle, {@code forward} blocks along {@code yaw}. */
	private void spawnAtMuzzle(ParticleOptions particle, int count, float yaw,
		double forward, double up) {
		double dirX = -Mth.sin(yaw * Mth.DEG_TO_RAD);
		double dirZ = Mth.cos(yaw * Mth.DEG_TO_RAD);
		for (int i = 0; i < count; i++) {
			level().addParticle(particle, getX() + dirX * forward, getY() + up, getZ() + dirZ * forward,
				random.nextGaussian() * 0.03, 0.05, random.nextGaussian() * 0.03);
		}
	}

	/**
	 * Fed by a player (taming, breeding or growing food): crumbs of the food fall from the muzzle, as when a player
	 * eats. Sent by the server, like the vanilla eating particles.
	 */
	@Override
	protected void usePlayerItem(Player player, InteractionHand hand, ItemStack stack) {
		if (level() instanceof ServerLevel server && !stack.isEmpty()) {
			float yaw = yHeadRot * Mth.DEG_TO_RAD;
			double forward = isBaby() ? CALF_MOUTH_FORWARD : ADULT_MOUTH_FORWARD;
			server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, stack.copyWithCount(1)),
				getX() - Mth.sin(yaw) * forward, getY() + (isBaby() ? CALF_MOUTH_UP : ADULT_MOUTH_UP),
				getZ() + Mth.cos(yaw) * forward, 8, 0.1, 0.05, 0.1, 0.05);
		}
		super.usePlayerItem(player, hand, stack);
	}

	/** Set by {@link CalfPlayGoal} on the server. */
	void setPlaying(boolean playing) {
		this.playing = playing;
	}

	/** Set by {@link HerdGoal} on the server. */
	void setHerded(boolean herded) {
		this.herded = herded;
	}

	public boolean isGrazing() {
		return entityData.get(DATA_GRAZING);
	}

	/** Set by {@link GrazeGoal} on the server. */
	void setGrazing(boolean grazing) {
		entityData.set(DATA_GRAZING, grazing);
	}

	/** Client only: whether the strike animation is playing. */
	public boolean isStriking() {
		AnimationController<?> action = getAnimatableInstanceCache().getManagerForId(getId()).getAnimationControllers().get(ACTION_CONTROLLER);
		return action != null && action.isPlayingTriggeredAnimation();
	}

	@Override
	public float getAgeScale() {
		return isBaby() ? BABY_SCALE : 1.0F;
	}

	// --- Interactions ---

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (isInRodeo()) {
			return InteractionResult.PASS;
		}
		ItemStack stack = player.getItemInHand(hand);
		if (stack.is(ModTags.SHEARS) && readyForShearing()) {
			// Same as the vanilla sheep.
			if (!level().isClientSide) {
				shear(SoundSource.PLAYERS);
				gameEvent(GameEvent.SHEAR, player);
				stack.hurtAndBreak(1, player, getSlotForHand(hand));
			}
			return InteractionResult.sidedSuccess(level().isClientSide);
		}
		boolean pouch = stack.is(ModItems.EXCELLENCE_POUCH.get());
		// Feeding wakes a sleeping bovine up, so it can be tamed or bred at night like during the day.
		if (!level().isClientSide && (isFood(stack) || stack.is(ModTags.BOVINE_TAMING_FOOD))) {
			wakeUp();
		}
		if (pouch && isBaby()) {
			usePlayerItem(player, hand, stack);
			// Only the server knows the actual age. A zero-second advance still plays the vanilla client particles.
			int seconds = level().isClientSide ? 0
				: (int) Math.ceilDiv(-(long) getAge(), POUCH_GROWTH_DIVISOR * SharedConstants.TICKS_PER_SECOND);
			ageUp(seconds, true);
			return InteractionResult.sidedSuccess(level().isClientSide);
		}
		if (isWild() && stack.is(ModTags.BOVINE_TAMING_FOOD)) {
			if (!level().isClientSide) {
				tame(player, hand, stack);
			}
			return InteractionResult.sidedSuccess(level().isClientSide);
		}
		if (canWearAccessories()) {
			if (isMilkable()) {
				if (stack.is(Items.BUCKET)) {
					return milk(player, hand, stack);
				}
				// Let an offhand bucket take precedence over opening the accessory inventory with an empty hand.
				if (hand == InteractionHand.MAIN_HAND && stack.isEmpty() && !player.isSecondaryUseActive()
					&& player.getOffhandItem().is(Items.BUCKET)) {
					return InteractionResult.PASS;
				}
			}
			if (player.isSecondaryUseActive() || (stack.isEmpty() && hand == InteractionHand.MAIN_HAND)) {
				return openAccessoryInventory(player);
			}
			Optional<AccessorySlot> accessorySlot = BovineAccessories.slotFor(stack);
			if (accessorySlot.isPresent()) {
				if (!tryEquipAccessory(player, stack, accessorySlot.get())) {
					return openAccessoryInventory(player);
				}
				return InteractionResult.sidedSuccess(level().isClientSide);
			}
		}
		boolean wasInLove = isInLove();
		InteractionResult result = super.mobInteract(player, hand);
		if (!level().isClientSide && pouch && !wasInLove && isInLove()) {
			excellenceBreedingFeed = true;
		}
		return result;
	}

	private InteractionResult milk(Player player, InteractionHand hand, ItemStack bucket) {
		if (level().isClientSide) {
			// The server plays the sound and swings the hand when it accepts the interaction.
			return InteractionResult.CONSUME;
		}
		Item milk = tryMilk();
		if (milk == null) {
			return InteractionResult.FAIL;
		}
		player.setItemInHand(hand, ItemUtils.createFilledResult(bucket, player, milk.getDefaultInstance()));
		return InteractionResult.SUCCESS;
	}

	// --- Shearing ---

	public boolean isSheared() {
		return entityData.get(DATA_SHEARED);
	}

	public void setSheared(boolean sheared) {
		entityData.set(DATA_SHEARED, sheared);
	}

	/** Tamed adult cold beef breeds with their coat. Also read by dispensers holding shears. */
	@Override
	public boolean readyForShearing() {
		return isAlive() && !isSheared() && !isBaby() && isTamed()
			&& BovineDomestication.canBeSheared(getPath().orElse(null), getStage());
	}

	/** Server only: shears the coat and drops the {@code shearing/bovine} loot, like a sheep drops its wool. */
	@Override
	public void shear(SoundSource source) {
		level().playSound(null, this, SoundEvents.SHEEP_SHEAR, source, 1.0F, 1.0F);
		setSheared(true);
		if (!(level() instanceof ServerLevel server)) {
			return;
		}
		LootParams params = new LootParams.Builder(server)
			.withParameter(LootContextParams.ORIGIN, position())
			.withParameter(LootContextParams.THIS_ENTITY, this)
			.create(LootContextParamSets.SHEARING);
		for (ItemStack wool : server.getServer().reloadableRegistries().getLootTable(SHEARING_LOOT).getRandomItems(params)) {
			ItemEntity item = spawnAtLocation(wool, 1);
			if (item != null) {
				// The same spread as the sheep's wool (the difference of two random floats).
				item.setDeltaMovement(item.getDeltaMovement().add(random.triangle(0.0, 0.1), random.nextFloat() * 0.05F,
					random.triangle(0.0, 0.1)));
			}
		}
	}

	/** Eating grass grows the coat back, as for a sheep. */
	@Override
	public void ate() {
		super.ate();
		setSheared(false);
	}

	/** Tamed adults of the dairy and mixed lines give milk from the stage after Bos taurus. */
	public boolean isMilkable() {
		return canWearAccessories() && getFamily().orElse(null) == Family.YIELD
			&& getStage() > BovineDomestication.BOS_TAURUS_STAGE;
	}

	/**
	 * Server only: milks this bovine if it can be milked and its cooldown is over, and returns the milk bucket to give,
	 * or {@code null}. The climate determines the milk type.
	 */
	@Nullable
	public Item tryMilk() {
		long gameTime = level().getGameTime();
		if (!isMilkable() || gameTime < milkReadyAt) {
			return null;
		}
		milkReadyAt = gameTime + (long) LivestockCraft.config().milkCooldownSeconds() * SharedConstants.TICKS_PER_SECOND;
		playSound(SoundEvents.COW_MILK, 1.0F, 1.0F);
		return switch (getClimate()) {
			case COLD -> ModItems.ALPINE_MILK_BUCKET.get();
			case WARM -> ModItems.ZEBU_MILK_BUCKET.get();
			case TEMPERATE -> Items.MILK_BUCKET;
		};
	}

	// --- Accessories ---

	/** Only tamed adult bovines can wear accessories and open their accessory inventory. */
	public boolean canWearAccessories() {
		return isTamed() && !isBaby();
	}

	public ItemStack getAccessory(AccessorySlot slot) {
		return entityData.get(accessorFor(slot));
	}

	public Container getAccessoryContainer() {
		return accessories;
	}

	private SimpleContainer createAccessoryContainer() {
		SimpleContainer container = new SimpleContainer(AccessorySlot.COUNT) {
			@Override
			public int getMaxStackSize() {
				return 1;
			}

			@Override
			public boolean canPlaceItem(int slot, ItemStack stack) {
				return AccessorySlot.byIndex(slot).map(s -> BovineAccessories.accepts(s, stack)).orElse(false);
			}
		};
		container.addListener(c -> syncAccessories());
		return container;
	}

	private static EntityDataAccessor<ItemStack> accessorFor(AccessorySlot slot) {
		return switch (slot) {
			case HEAD -> DATA_HEAD_ACCESSORY;
			case BODY -> DATA_BODY_ACCESSORY;
		};
	}

	private void syncAccessories() {
		if (level().isClientSide) {
			return;
		}
		for (AccessorySlot slot : AccessorySlot.VALUES) {
			EntityDataAccessor<ItemStack> accessor = accessorFor(slot);
			ItemStack current = accessories.getItem(slot.index());
			if (!ItemStack.matches(entityData.get(accessor), current)) {
				entityData.set(accessor, current.copy());
			}
		}
	}

	private boolean tryEquipAccessory(Player player, ItemStack stack, AccessorySlot slot) {
		if (level().isClientSide) {
			return getAccessory(slot).isEmpty();
		}
		if (!accessories.getItem(slot.index()).isEmpty()) {
			return false;
		}
		accessories.setItem(slot.index(), stack.copyWithCount(1));
		if (!player.hasInfiniteMaterials()) {
			stack.shrink(1);
		}
		playSound(SoundEvents.LLAMA_SWAG.value(), 1.0F, 1.0F);
		return true;
	}

	private InteractionResult openAccessoryInventory(Player player) {
		if (player instanceof ServerPlayer serverPlayer) {
			LivestockCraft.xplat().openEntityMenu(serverPlayer,
				new SimpleMenuProvider((syncId, inv, p) -> new BovineInventoryMenu(syncId, inv, accessories, this),
					getDisplayName()),
				getId());
		}
		// Opening the menu with an accessory in hand must not count as equipping it.
		return InteractionResult.SUCCESS_NO_ITEM_USED;
	}

	@Override
	protected void dropEquipment() {
		super.dropEquipment();
		for (int i = 0; i < accessories.getContainerSize(); i++) {
			ItemStack stack = accessories.getItem(i);
			if (!stack.isEmpty() && !EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
				spawnAtLocation(stack);
				accessories.setItem(i, ItemStack.EMPTY);
			}
		}
	}

	/**
	 * Every calf can eat an Excellence Pouch. Tamed adults below Bos taurus also accept it as breeding food.
	 * Otherwise, tamed bovines eat vanilla cow food and wild ones eat their own breeding food.
	 */
	@Override
	public boolean isFood(ItemStack stack) {
		if (stack.is(ModItems.EXCELLENCE_POUCH.get()) && (isBaby() || (isTamed() && getStage() < BovineDomestication.BOS_TAURUS_STAGE))) {
			return true;
		}
		return stack.is(isTamed() ? ItemTags.COW_FOOD : ModTags.BOVINE_WILD_BREEDING_FOOD);
	}

	@Override
	public void setInLove(@Nullable Player player) {
		excellenceBreedingFeed = false;
		super.setInLove(player);
	}

	@Override
	public void resetLove() {
		// The ride restores paused love afterward, even if a hit resets vanilla's active timer.
		if (rodeo.pausedInLoveTime() == 0) {
			excellenceBreedingFeed = false;
		}
		super.resetLove();
	}

	/** Spawn rules of the vanilla cow, plus climate-specific ground. */
	public static boolean checkBovineSpawnRules(EntityType<BovineEntity> type, LevelAccessor level, MobSpawnType spawnType,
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

	/** Only natural spawns take their climate from the biome. */
	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
		@Nullable SpawnGroupData spawnGroupData) {
		if (spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION) {
			var biome = level.getBiome(blockPosition());
			if (biome.is(ModTags.SPAWNS_COLD_BOVINES)) {
				setClimate(Climate.COLD);
			} else if (biome.is(ModTags.SPAWNS_WARM_BOVINES)) {
				setClimate(Climate.WARM);
			}
		}
		return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
	}

	/** Two bovines breed only at the same rate, climate and line once it is assigned. */
	@Override
	public boolean canMate(Animal otherAnimal) {
		return otherAnimal instanceof BovineEntity other && !isInRodeo() && !other.isInRodeo()
			&& other.isTamed() == isTamed() && other.getRate() == getRate() && other.getClimate() == getClimate()
			&& entityData.get(DATA_PATH).equals(other.entityData.get(DATA_PATH)) && super.canMate(otherAnimal);
	}

	/**
	 * Calf of two tamed parents: tamed, one step (5%) above its parents, up to {@link DomesticationMath#MAX_RATE}.
	 * Two 5% parents give a 10% calf, two 10% parents a 15% calf. The calf of two wild parents is wild, at 0%. Also
	 * called by vanilla with this bovine as both parents when a spawn egg is used on it.
	 */
	@Nullable
	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
		BovineEntity child = ModEntities.BOVINE.get().create(level);
		if (child != null) {
			child.setClimate(getClimate());
		}
		if (child != null && otherParent instanceof BovineEntity other && isTamed() && other.isTamed()) {
			OptionalInt lock = DomesticationMath.inheritLock(getLock(), other.getLock());
			int rate = DomesticationMath.childRate(getRate(), other.getRate(), lock,
				LivestockCraft.config().domestication().stepsGainedPerBirth(), BovineDomestication.STAGE_THRESHOLDS);
			child.setTamed(true);
			child.setLock(lock);
			child.setRate(rate);
			getPath().ifPresent(child::assignBreedPath);
			if (child.needsBreedPath()) {
				boolean breeding = !equals(other);
				child.assignBreedPath(BuiltinPathRegistry.line(getClimate(),
					breeding && isInLove() && excellenceBreedingFeed,
					breeding && other.isInLove() && other.excellenceBreedingFeed));
			}
		}
		return child;
	}

	// --- Domestication data ---

	@Override
	protected List<Integer> stageThresholds() {
		return BovineDomestication.STAGE_THRESHOLDS;
	}

	/**
	 * Localized breed name of this bovine at its current stage and path.
	 * Used both as the entity's default type name (HUD mods like Jade/WTHIT, screens, death messages) and in the passport.
	 */
	@Override
	public Component getBreedName() {
		Component name = BREED_NAMES.get(getSkinId());
		return name != null ? name : getType().getDescription();
	}

	private static Map<String, Component> breedNames() {
		Map<String, Component> names = new HashMap<>();
		for (BreedPath path : PATHS.all()) {
			for (String skin : path.skinIds()) {
				names.put(skin, Component.translatable("livestockcraft.breed." + skin));
			}
		}
		names.put("aurochs_tame_cold", Component.translatable("livestockcraft.breed.aurochs_tame_cold"));
		// The temperate Aurochs keeps the entity name.
		names.remove("aurochs");
		names.remove("aurochs_tame");
		return Map.copyOf(names);
	}

	/** Model and texture stem of this bovine as an adult. */
	public String getSkinId() {
		if (skinId.isEmpty()) {
			skinId = BovineDomestication.skinId(getClimate(), getPath().orElse(null), isTamed(), getStage());
		}
		return skinId;
	}

	@Override
	public ItemStack getPickResult() {
		return ModItems.bovineSpawnEggFor(getClimate(), isTamed(), getStage(), getPath().orElse(null));
	}

	/** On the Prim'Holstein path, the temperate dairy line. */
	public boolean isPrimHolsteinLine() {
		return entityData.get(DATA_PATH).equals(BuiltinPathRegistry.PRIM_HOLSTEIN.id());
	}

	public Optional<String> getPathId() {
		String id = entityData.get(DATA_PATH);
		return id.isEmpty() ? Optional.empty() : Optional.of(id);
	}

	/** The breed path, empty if the animal has none or its id is unknown. */
	public Optional<BreedPath> getPath() {
		return getPathId().flatMap(PATHS::byId);
	}

	public void setPathId(@Nullable String pathId) {
		entityData.set(DATA_PATH, pathId == null ? "" : pathId);
	}

	private boolean needsBreedPath() {
		return isTamed() && getStage() >= BovineDomestication.BOS_TAURUS_STAGE && entityData.get(DATA_PATH).isEmpty();
	}

	private void assignBreedPath(BreedPath path) {
		setPathId(path.id());
		setFamily(path.family());
	}

	public Optional<Family> getFamily() {
		return Family.byId(entityData.get(DATA_FAMILY));
	}

	public void setFamily(@Nullable Family family) {
		entityData.set(DATA_FAMILY, family == null ? "" : family.id());
	}

	public Climate getClimate() {
		return Climate.fromSaved(entityData.get(DATA_CLIMATE));
	}

	public void setClimate(Climate climate) {
		entityData.set(DATA_CLIMATE, climate.id());
	}

	/** Stage this animal is locked at, if any. */
	public OptionalInt getLock() {
		return entityData.get(DATA_LOCK);
	}

	public void setLock(OptionalInt stage) {
		if (stage.isPresent() && (stage.getAsInt() < 0 || stage.getAsInt() >= BovineDomestication.STAGE_COUNT)) {
			throw new IllegalArgumentException("Lock stage out of range: " + stage.getAsInt());
		}
		entityData.set(DATA_LOCK, stage);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		getPathId().ifPresent(id -> tag.putString(TAG_PATH, id));
		getFamily().ifPresent(family -> tag.putString(TAG_FAMILY, family.id()));
		tag.putString(TAG_CLIMATE, getClimate().id());
		getLock().ifPresent(stage -> tag.putInt(TAG_LOCK, stage));
		if (milkReadyAt > level().getGameTime()) {
			tag.putLong(TAG_MILK_READY_AT, milkReadyAt);
		}
		if (isSheared()) {
			tag.putBoolean(TAG_SHEARED, true);
		}
		if (getBestRodeoTimeMs() > 0) {
			tag.putInt(TAG_BEST_RODEO_MS, getBestRodeoTimeMs());
			if (!getBestRodeoPlayer().isEmpty()) {
				tag.putString(TAG_BEST_RODEO_PLAYER, getBestRodeoPlayer());
			}
		}
		if (rodeo.pausedInLoveTime() > 0) {
			tag.putInt("InLove", rodeo.pausedInLoveTime());
		}
		if (excellenceBreedingFeed && (isInLove() || rodeo.pausedInLoveTime() > 0)) {
			tag.putBoolean(TAG_EXCELLENCE_FEED, true);
		}
		saveAccessories(tag);
	}

	// ListTag is required by Minecraft's NBT Tag serialization API.
	@SuppressWarnings("PMD.LooseCoupling")
	private void saveAccessories(CompoundTag tag) {
		ListTag accessoryList = new ListTag();
		for (int i = 0; i < accessories.getContainerSize(); i++) {
			ItemStack stack = accessories.getItem(i);
			if (!stack.isEmpty()) {
				CompoundTag entry = new CompoundTag();
				entry.putByte(TAG_SLOT, (byte) i);
				accessoryList.add(stack.save(registryAccess(), entry));
			}
		}
		if (!accessoryList.isEmpty()) {
			tag.put(TAG_ACCESSORIES, accessoryList);
		}
	}

	/** Initial data for a creative spawn egg. Temperate eggs omit the default climate. */
	public static CompoundTag createSpawnEggData(int rate, boolean calf, @Nullable BreedPath path, Climate climate) {
		CompoundTag tag = new CompoundTag();
		if (climate != Climate.TEMPERATE) {
			tag.putString(TAG_CLIMATE, climate.id());
		}
		tag.putString("id", LivestockCraft.id("bovine").toString());
		tag.putBoolean(TAG_TAMED, rate > 0);
		tag.putInt(TAG_RATE, rate);
		if (path != null) {
			tag.putString(TAG_PATH, path.id());
			tag.putString(TAG_FAMILY, path.family().id());
		}
		if (calf) {
			tag.putInt("Age", BABY_START_AGE);
		}
		return tag;
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		setPathId(tag.contains(TAG_PATH, Tag.TAG_STRING) ? tag.getString(TAG_PATH) : null);
		setFamily(Family.byId(tag.getString(TAG_FAMILY)).orElse(null));
		// Read before the path migration below, which picks the line of the climate.
		setClimate(Climate.fromSaved(tag.getString(TAG_CLIMATE)));
		if (needsBreedPath()) {
			// Old saves already used the beef breeds from stage 3 onward. Bos taurus is shared.
			boolean beef = getStage() != BovineDomestication.BOS_TAURUS_STAGE;
			assignBreedPath(BuiltinPathRegistry.line(getClimate(), beef, beef));
		}
		excellenceBreedingFeed = isInLove() && tag.getBoolean(TAG_EXCELLENCE_FEED);
		int lock = tag.contains(TAG_LOCK, Tag.TAG_INT) ? tag.getInt(TAG_LOCK) : -1;
		setLock(lock >= 0 && lock < BovineDomestication.STAGE_COUNT ? OptionalInt.of(lock) : OptionalInt.empty());
		milkReadyAt = tag.getLong(TAG_MILK_READY_AT);
		setSheared(tag.getBoolean(TAG_SHEARED));
		setBestRodeoTimeMs(tag.getInt(TAG_BEST_RODEO_MS));
		setBestRodeoPlayer(tag.contains(TAG_BEST_RODEO_PLAYER, Tag.TAG_STRING) ? tag.getString(TAG_BEST_RODEO_PLAYER) : "");
		loadAccessories(tag);
	}

	// --- Rodeo ---

	public boolean isInRodeo() {
		return entityData.get(DATA_RODEO);
	}

	public int getBestRodeoTimeMs() {
		return entityData.get(DATA_BEST_RODEO_MS);
	}

	public void setBestRodeoTimeMs(int bestTimeMs) {
		entityData.set(DATA_BEST_RODEO_MS, Math.max(0, bestTimeMs));
	}

	public String getBestRodeoPlayer() {
		return entityData.get(DATA_BEST_RODEO_PLAYER);
	}

	public void setBestRodeoPlayer(@Nullable String playerName) {
		entityData.set(DATA_BEST_RODEO_PLAYER, playerName == null ? "" : playerName);
	}

	/** Whether the rope can be used, before checking taming and age for player feedback. */
	public boolean isAvailableForRodeo() {
		return isAlive() && !isNoAi() && !isInRodeo() && !isVehicle();
	}

	/** Starts a rodeo ride with {@code player} mounted on this domesticated adult bovine. Server side only. */
	public void startRodeo(ServerPlayer player) {
		if (!level().isClientSide && isAvailableForRodeo() && isTamed() && !isBaby()) {
			rodeo.start(player);
		}
	}

	/** Processes one movement key press received from {@code player}. Server side only. */
	public void handleRodeoInput(ServerPlayer player, RodeoPrompt prompt) {
		if (!level().isClientSide) {
			rodeo.handleInput(player, prompt);
		}
	}

	/** Cancels the rodeo immediately when {@code player} disconnects so they reconnect safely dismounted. */
	public void cancelRodeoForDisconnect(ServerPlayer player) {
		if (!level().isClientSide) {
			rodeo.cancelForDisconnect(player);
		}
	}

	/** Set by {@link BovineRodeoRide}. */
	void setInRodeo(boolean inRodeo) {
		entityData.set(DATA_RODEO, inRodeo);
	}

	/** Stops whatever the bovine was doing as a ride starts. */
	void calmForRodeo() {
		wakeUp();
		setGrazing(false);
		setTarget(null);
		setLastHurtByMob(null);
		calmDown();
		getNavigation().stop();
	}

	/** Makes the bovine jolt under its rider, on a missed or late key press. */
	void rodeoJolt() {
		if (rodeoGoal != null) {
			rodeoGoal.triggerJolt();
		}
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return passenger instanceof Player && isTamed() && !isBaby() && !isVehicle();
	}

	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
		return super.getPassengerAttachmentPoint(entity, dimensions, partialTick).add(0.0, 0.14 * getScale(), 0.0);
	}

	@Override
	protected void removePassenger(Entity passenger) {
		super.removePassenger(passenger);
		if (!level().isClientSide) {
			rodeo.onPassengerRemoved(passenger);
		}
	}

	@Override
	public void die(DamageSource source) {
		if (!level().isClientSide && isInRodeo()) {
			rodeo.cancel(true);
		}
		super.die(source);
	}

	@Override
	public void remove(RemovalReason reason) {
		if (!level().isClientSide && isInRodeo()) {
			rodeo.cancel(true);
		}
		super.remove(reason);
	}

	// ListTag is required by CompoundTag.getList / getCompound.
	@SuppressWarnings("PMD.LooseCoupling")
	private void loadAccessories(CompoundTag tag) {
		for (int i = 0; i < AccessorySlot.COUNT; i++) {
			accessories.setItem(i, ItemStack.EMPTY);
		}
		if (tag.contains(TAG_ACCESSORIES, Tag.TAG_LIST)) {
			ListTag accessoryList = tag.getList(TAG_ACCESSORIES, Tag.TAG_COMPOUND);
			for (int i = 0; i < accessoryList.size(); i++) {
				CompoundTag entry = accessoryList.getCompound(i);
				int slot = entry.getByte(TAG_SLOT) & 255;
				if (slot < AccessorySlot.COUNT) {
					ItemStack stack = ItemStack.parse(registryAccess(), entry).orElse(ItemStack.EMPTY);
					// Tags govern new insertions. Keep existing equipment recoverable after a datapack change.
					if (!stack.isEmpty()) {
						accessories.setItem(slot, stack);
					}
				}
			}
		}
	}

	// --- Sounds (vanilla cow) ---

	/** Silent while asleep: the sleeping breath is played on the client instead, see {@link #breatheOut}. */
	@Nullable
	@Override
	protected SoundEvent getAmbientSound() {
		return isAsleep() ? null : SoundEvents.COW_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.COW_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.COW_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		playSound(SoundEvents.COW_STEP, 0.15F, 1.0F);
	}

	@Override
	protected float getSoundVolume() {
		return 0.4F;
	}

	/** Keeps the vanilla pitch variation, with a deeper voice for adults. */
	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * (isBaby() ? CALF_VOICE_PITCH : ADULT_VOICE_PITCH);
	}

	// --- GeckoLib ---

	@Nullable
	@Override
	protected RawAnimation overridingAnimation() {
		return isInRodeo() ? RODEO : null;
	}

	@Override
	protected RawAnimation standingAnimation() {
		if (isDancing()) {
			return DANCE;
		}
		return isGrazing() ? EAT : super.standingAnimation();
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		super.registerControllers(controllers);
		// One-shot actions played over the movement, started from the server with triggerAnim.
		controllers.add(new AnimationController<>(this, ACTION_CONTROLLER, 0, state -> PlayState.STOP)
			.triggerableAnim(STRIKE_TRIGGER, DefaultAnimations.ATTACK_STRIKE));
	}

	/** Same as the allay's: a playing jukebox repeats its event every second, so a bovine walking up joins in. */
	private final class JukeboxListener implements GameEventListener {
		private final PositionSource source = new EntityPositionSource(BovineEntity.this, 0.0F);

		@Override
		public PositionSource getListenerSource() {
			return source;
		}

		@Override
		public int getListenerRadius() {
			return Mth.ceil(JUKEBOX_REACH);
		}

		@Override
		public boolean handleGameEvent(ServerLevel level, Holder<GameEvent> event, GameEvent.Context context, Vec3 pos) {
			if (event.is(GameEvent.JUKEBOX_PLAY) || event.is(GameEvent.JUKEBOX_STOP_PLAY)) {
				setJukeboxPlaying(BlockPos.containing(pos), event.is(GameEvent.JUKEBOX_PLAY));
				return true;
			}
			return false;
		}
	}
}
