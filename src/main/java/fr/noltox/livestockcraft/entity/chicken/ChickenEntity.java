package fr.noltox.livestockcraft.entity.chicken;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.domestication.Climate;
import fr.noltox.livestockcraft.domestication.DomesticationMath;
import fr.noltox.livestockcraft.domestication.chicken.ChickenDomestication;
import fr.noltox.livestockcraft.entity.DomesticAnimal;
import fr.noltox.livestockcraft.registry.ModEntities;
import fr.noltox.livestockcraft.registry.ModItems;
import fr.noltox.livestockcraft.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.RawAnimation;

import java.util.List;
import java.util.OptionalInt;

/**
 * The LivestockCraft chicken. One entity type covers every breed: the wild Red Junglefowl and its domesticated forms
 * differ only by their climate and domestication rate. The sex is drawn at birth: hens lay eggs, roosters crow at dawn.
 */
public class ChickenEntity extends DomesticAnimal {

	private static final EntityDataAccessor<Boolean> DATA_ROOSTER =
		SynchedEntityData.defineId(ChickenEntity.class, EntityDataSerializers.BOOLEAN);
	/** True while the peck goal runs on the server, so clients play its animation. */
	private static final EntityDataAccessor<Boolean> DATA_PECKING =
		SynchedEntityData.defineId(ChickenEntity.class, EntityDataSerializers.BOOLEAN);
	/** True while the crow goal runs on the server, so clients play its animation. */
	private static final EntityDataAccessor<Boolean> DATA_CROWING =
		SynchedEntityData.defineId(ChickenEntity.class, EntityDataSerializers.BOOLEAN);

	private static final String TAG_ROOSTER = "Rooster";
	/** Same key as the vanilla chicken. */
	private static final String TAG_EGG_LAY_TIME = "EggLayTime";

	/** Transition ticks before the peck or crow animation starts. */
	static final int TRANSITION_TICKS = MOVEMENT_TRANSITION_TICKS;
	private static final RawAnimation PECK = RawAnimation.begin().thenPlay("misc.pecking");
	private static final RawAnimation CROW = RawAnimation.begin().thenPlay("misc.crow");
	/** Length of misc.sleep_loop: 4 s, for adults and chicks. */
	private static final float BREATH_TICKS = 80.0F;
	/** Where the "Z" of a sleeping chicken appears, in blocks ahead of and above its position. */
	private static final double ADULT_ZZZ_FORWARD = 0.4;
	private static final double ADULT_ZZZ_UP = 0.7;
	private static final double CHICK_ZZZ_FORWARD = 0.1;
	private static final double CHICK_ZZZ_UP = 0.3;
	private static final int BODY_DUST_COUNT = 3;
	/** The egg timer is drawn on the first tick of a laying hen, once its breed is known. */
	private static final int EGG_TIME_UNSET = -1;
	private static final int EGG_SEARCH_TICKS = 20 * 15;

	/** Wing flapping of the vanilla chicken, for its slow fall. */
	private float flap;
	private float flapO;
	private float flapSpeed;
	private float flapSpeedO;
	private float flapping = 1.0F;
	private float nextFlap = 1.0F;
	/** Server only: ticks before the next egg. */
	private int eggTime = EGG_TIME_UNSET;
	/** Server only: how long this egg can wait for an available laying site. */
	private long eggSearchDeadline = Long.MAX_VALUE;
	/** Server only: dawn of the last crow, see {@link CrowSchedule#dawn}. */
	private long lastCrowDawn = Long.MIN_VALUE;

	// Same call as in the vanilla constructor.
	@SuppressWarnings("PMD.ConstructorCallsOverridableMethod")
	public ChickenEntity(EntityType<? extends ChickenEntity> type, Level level) {
		super(type, level);
		// Same as the vanilla chicken: it crosses water.
		setPathfindingMalus(PathType.WATER, 0.0F);
		// Server only: a client receives the sex only when it is not the default one.
		if (!level.isClientSide) {
			entityData.set(DATA_ROOSTER, random.nextBoolean());
		}
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, fleeGoal(1.4));
		goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		goalSelector.addGoal(2, new FindLayingSiteGoal(this));
		goalSelector.addGoal(3, sleepGoal());
		goalSelector.addGoal(3, new TemptGoal(this, 1.0, stack -> stack.is(ItemTags.CHICKEN_FOOD), false));
		goalSelector.addGoal(4, rainShelterGoal());
		goalSelector.addGoal(5, followParentGoal(1.1));
		goalSelector.addGoal(6, new CrowGoal(this));
		goalSelector.addGoal(7, new PeckGoal(this));
		goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 1.0));
		goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 6.0F));
		goalSelector.addGoal(10, new RandomLookAroundGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_ROOSTER, false);
		builder.define(DATA_PECKING, false);
		builder.define(DATA_CROWING, false);
	}

	// --- Ticking ---

	/** Flaps and falls slowly as the vanilla chicken, then lays eggs. */
	@Override
	public void aiStep() {
		super.aiStep();
		flapO = flap;
		flapSpeedO = flapSpeed;
		flapSpeed = Mth.clamp(flapSpeed + (onGround() ? -0.3F : 1.2F), 0.0F, 1.0F);
		if (!onGround() && flapping < 1.0F) {
			flapping = 1.0F;
		}
		flapping *= 0.9F;
		Vec3 movement = getDeltaMovement();
		if (!onGround() && movement.y < 0.0) {
			setDeltaMovement(movement.multiply(1.0, 0.6, 1.0));
		}
		flap += flapping * 2.0F;
		if (!level().isClientSide && isAlive() && !isBaby() && !isRooster()) {
			tickEgg();
		}
	}

	private void tickEgg() {
		if (eggTime < 0) {
			resetEggTimer();
			return;
		}
		if (eggTime > 0 && --eggTime > 0) {
			return;
		}
		if (!canSeekLayingSite() || level().getGameTime() >= eggSearchDeadline) {
			layEggOnGround();
		} else if (eggSearchDeadline == Long.MAX_VALUE) {
			eggSearchDeadline = level().getGameTime() + EGG_SEARCH_TICKS;
		}
	}

	private boolean canSeekLayingSite() {
		return isTamed() && !isNoAi() && !isPassenger() && !isVehicle() && !isLeashed();
	}

	boolean isReadyForLayingSite() {
		return eggTime == 0 && isAlive() && !isBaby() && !isRooster() && canSeekLayingSite();
	}

	void extendEggSearchDeadline(long deadline) {
		eggSearchDeadline = Math.max(eggSearchDeadline, deadline);
	}

	Item eggItem() {
		return switch (getClimate()) {
			case TEMPERATE -> Items.EGG;
			case COLD -> ModItems.COLD_EGG.get();
			case WARM -> ModItems.WARM_EGG.get();
		};
	}

	void layEggOnGround() {
		playSound(SoundEvents.CHICKEN_EGG, 1.0F, (float) random.triangle(1.0, 0.2));
		spawnAtLocation(eggItem());
		gameEvent(GameEvent.ENTITY_PLACE);
		resetEggTimer();
	}

	/** Starts the next laying interval after the egg has been laid, including inside a nest or coop. */
	public void resetEggTimer() {
		eggTime = nextEggTime();
		eggSearchDeadline = Long.MAX_VALUE;
	}

	private int nextEggTime() {
		return LivestockCraft.config().chickens().layTime(getStage()).nextTicks(random::nextInt);
	}

	@Override
	protected boolean isFlapping() {
		return flyDist > nextFlap;
	}

	@Override
	protected void onFlap() {
		nextFlap = flyDist + flapSpeed / 2.0F;
	}

	/** Client only: how far the wings are raised while falling, in radians, as the vanilla model. */
	public float getWingAngle(float partialTick) {
		return (Mth.sin(Mth.lerp(partialTick, flapO, flap)) + 1.0F) * Mth.lerp(partialTick, flapSpeedO, flapSpeed);
	}

	private boolean isPecking() {
		return entityData.get(DATA_PECKING);
	}

	/** Set by {@link PeckGoal} on the server. */
	void setPecking(boolean pecking) {
		entityData.set(DATA_PECKING, pecking);
	}

	private boolean isCrowing() {
		return entityData.get(DATA_CROWING);
	}

	/** Set by {@link CrowGoal} on the server. */
	void setCrowing(boolean crowing) {
		entityData.set(DATA_CROWING, crowing);
	}

	long getLastCrowDawn() {
		return lastCrowDawn;
	}

	void setLastCrowDawn(long dawn) {
		lastCrowDawn = dawn;
	}

	// --- Interactions ---

	/** Any chicken food tames a wild chicken, then breeds tamed ones. It wakes a sleeping one up. */
	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (isFood(stack)) {
			if (!level().isClientSide) {
				wakeUp();
			}
			if (isWild()) {
				if (!level().isClientSide) {
					tame(player, hand, stack);
				}
				return InteractionResult.sidedSuccess(level().isClientSide);
			}
		}
		return super.mobInteract(player, hand);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(ItemTags.CHICKEN_FOOD);
	}

	/** Any two chickens at the same rate and climate, whatever their sex, so farms need no sorting. */
	@Override
	public boolean canMate(Animal otherAnimal) {
		return otherAnimal instanceof ChickenEntity other && other.isTamed() == isTamed() && other.getRate() == getRate()
			&& other.getClimate() == getClimate() && super.canMate(otherAnimal);
	}

	/**
	 * Chick of two tamed parents: tamed, one step (5%) above them. Also called by vanilla with this chicken as both
	 * parents when a spawn egg is used on it.
	 */
	@Nullable
	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
		ChickenEntity child = ModEntities.CHICKEN.get().create(level);
		if (child != null) {
			child.setClimate(getClimate());
		}
		if (child != null && otherParent instanceof ChickenEntity other && isTamed() && other.isTamed()) {
			child.setTamed(true);
			child.setRate(DomesticationMath.childRate(getRate(), other.getRate(), OptionalInt.empty(),
				LivestockCraft.config().domestication().stepsGainedPerBirth(), ChickenDomestication.STAGE_THRESHOLDS));
		}
		return child;
	}

	// --- Domestication ---

	@Override
	protected List<Integer> stageThresholds() {
		return ChickenDomestication.STAGE_THRESHOLDS;
	}

	public boolean isRooster() {
		return entityData.get(DATA_ROOSTER);
	}

	/** The temperate Red Junglefowl, wild or tamed, has the name of the entity type. */
	@Override
	public Component getBreedName() {
		int stage = getStage();
		return stage < 2 && getClimate() == Climate.TEMPERATE ? getType().getDescription()
			: Component.translatable(ChickenDomestication.breedKey(ChickenDomestication.skinIds(getClimate()).get(stage)));
	}

	@Override
	public ItemStack getPickResult() {
		return ModItems.chickenSpawnEggFor(getClimate(), getStage());
	}

	/** Cold chickens never freeze in powder snow. They also walk on it, see {@code ColdAnimalPowderSnowMixin}. */
	@Override
	public boolean canFreeze() {
		return getClimate() != Climate.COLD && super.canFreeze();
	}

	/** Initial data for a creative spawn egg. The sex stays random. */
	public static CompoundTag createSpawnEggData(int rate, Climate climate) {
		CompoundTag tag = new CompoundTag();
		tag.putString(TAG_CLIMATE, climate.id());
		tag.putString("id", LivestockCraft.id("chicken").toString());
		tag.putBoolean(TAG_TAMED, rate > 0);
		tag.putInt(TAG_RATE, rate);
		return tag;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putBoolean(TAG_ROOSTER, isRooster());
		tag.putInt(TAG_EGG_LAY_TIME, eggTime);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		// Absent from a /summon with partial data: keep the random values.
		if (tag.contains(TAG_ROOSTER)) {
			entityData.set(DATA_ROOSTER, tag.getBoolean(TAG_ROOSTER));
		}
		if (tag.contains(TAG_EGG_LAY_TIME, Tag.TAG_ANY_NUMERIC)) {
			eggTime = tag.getInt(TAG_EGG_LAY_TIME);
		}
	}

	// --- Rest ---

	@Override
	protected float breathTicks() {
		return BREATH_TICKS;
	}

	@Override
	protected SoundEvent getSleepSound() {
		return ModSounds.CHICKEN_SLEEP.get();
	}

	@Override
	protected double zzzForward() {
		return isBaby() ? CHICK_ZZZ_FORWARD : ADULT_ZZZ_FORWARD;
	}

	@Override
	protected double zzzUp() {
		return isBaby() ? CHICK_ZZZ_UP : ADULT_ZZZ_UP;
	}

	@Override
	protected int bodyDustCount() {
		return BODY_DUST_COUNT;
	}

	// --- Sounds (vanilla chicken) ---

	/** Silent while asleep: the sleeping breath is played on the client instead. */
	@Nullable
	@Override
	protected SoundEvent getAmbientSound() {
		return isAsleep() ? null : SoundEvents.CHICKEN_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.CHICKEN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.CHICKEN_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		playSound(SoundEvents.CHICKEN_STEP, 0.15F, 1.0F);
	}

	// --- GeckoLib ---

	@Override
	protected boolean isHeadAnimated() {
		return super.isHeadAnimated() || isPecking() || isCrowing();
	}

	@Override
	protected RawAnimation standingAnimation() {
		if (isCrowing()) {
			return CROW;
		}
		return isPecking() ? PECK : super.standingAnimation();
	}
}
