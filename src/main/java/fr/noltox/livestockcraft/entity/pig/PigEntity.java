package fr.noltox.livestockcraft.entity.pig;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.domestication.Climate;
import fr.noltox.livestockcraft.domestication.DomesticationMath;
import fr.noltox.livestockcraft.entity.DomesticAnimal;
import fr.noltox.livestockcraft.entity.YoungPlayGoal;
import fr.noltox.livestockcraft.registry.ModEntities;
import fr.noltox.livestockcraft.registry.ModItems;
import fr.noltox.livestockcraft.registry.ModSounds;
import fr.noltox.livestockcraft.registry.ModTags;
import java.util.EnumSet;
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

public class PigEntity extends DomesticAnimal {
	public static final List<Integer> STAGES = List.of(0, 5, 25, 50, 75, 100);
	public static final List<String> SKINS = List.of("wild_boar_wild", "wild_boar", "feral_pig", "red_wattle", "jersey_red", "duroc");
	private static final EntityDataAccessor<Boolean> DIGGING =
		SynchedEntityData.defineId(PigEntity.class, EntityDataSerializers.BOOLEAN);
	private static final RawAnimation DIG = RawAnimation.begin().thenPlay("misc.dig");
	private static final RawAnimation SNOUT = RawAnimation.begin().thenPlay("misc.groin");
	// Client-side only. Each rendered pig has its own clock, independent of the herd.
	private int nextSnoutTick = -1;
	private boolean movingSnout;
	private int remaining = -1;
	/** Ticks between two drinks at a trough: as long as the vanilla breeding cooldown. */
	private static final int TROUGH_COOLDOWN = 6000;
	/**
	 * Ticks after which a pig may drink again to answer a partner in love. Twice as long as love lasts, so two pigs that
	 * cannot reach each other do not take turns until the trough is empty.
	 */
	private static final int TROUGH_ANSWER_DELAY = 1200;
	private static final String TAG_TROUGH_COOLDOWN = "TroughCooldown";
	/** Server only: game time from which this pig may drink at a trough again. */
	private long troughReadyAt;

	public PigEntity(EntityType<? extends PigEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Pig.createAttributes().add(Attributes.ATTACK_DAMAGE, 4.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DIGGING, false);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		// Wild adults charge whoever hurt them; tamed pigs and piglets flee like a vanilla pig.
		goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25, true) {
			@Override
			public boolean canUse() {
				return canFightBack() && super.canUse();
			}
		});
		// A wild adult also flees when it has no one to charge: attacker in creative, player on Peaceful or Easy, fire.
		goalSelector.addGoal(1, fleeGoal(1.25));
		targetSelector.addGoal(1, new HurtByTargetGoal(this) {
			@Override
			public boolean canUse() {
				return canFightBack() && super.canUse();
			}
		});
		goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		// Above tempting, seeking shelter, following and digging. Rain wakes a pig up if it is exposed.

		goalSelector.addGoal(2, sleepGoal());
		goalSelector.addGoal(3, new TemptGoal(this, 1.2, this::isFood, false));
		goalSelector.addGoal(4, rainShelterGoal());
		goalSelector.addGoal(4, new DrinkFromTroughGoal(this, 1.1));
		goalSelector.addGoal(5, followParentGoal(1.1));
		goalSelector.addGoal(5, new YoungPlayGoal(this, 1.25, 100, 800));
		goalSelector.addGoal(6, new DigGoal());
		goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0));
		goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0F));
		goalSelector.addGoal(9, new RandomLookAroundGoal(this));
	}

	private boolean canFightBack() {
		return isWild() && !isBaby();
	}

	@Override
	public boolean canAttack(LivingEntity target) {
		return canFightBack() && (!(target instanceof Player) || level().getDifficulty().getId() >= Difficulty.NORMAL.getId())
			&& super.canAttack(target);
	}

	@Override
	protected boolean canFlee() {
		return super.canFlee() && (!canFightBack() || getTarget() == null);
	}

	@Override
	protected boolean isInHurry() {
		return super.isInHurry() || getTarget() != null;
	}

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
		return stack.is(ItemTags.PIG_FOOD);
	}

	@Override
	public boolean canMate(Animal otherAnimal) {
		return otherAnimal instanceof PigEntity other && isSameBreed(other) && super.canMate(otherAnimal);
	}

	private boolean isSameBreed(PigEntity other) {
		return other.isTamed() == isTamed() && other.getRate() == getRate() && other.getClimate() == getClimate();
	}

	// --- Trough ---

	/** Whether a meal would have an effect, as when a player feeds this pig. Wild pigs are only tamed by hand. */
	boolean canBeFedByTrough() {
		return isTamed() && getAge() <= 0 && !isInLove();
	}

	/**
	 * Whether this pig looks for a trough. A partner in love shortens the wait: otherwise two pigs that once drank a
	 * minute apart would keep missing each other forever.
	 */
	boolean wantsTrough() {
		if (!canBeFedByTrough()) {
			return false;
		}
		long wait = troughReadyAt - level().getGameTime();
		return wait <= 0 || (!isBaby() && wait <= TROUGH_COOLDOWN - TROUGH_ANSWER_DELAY
			&& !level().getEntitiesOfClass(PigEntity.class, getBoundingBox().inflate(8.0),
				other -> other.isInLove() && isSameBreed(other)).isEmpty());
	}

	/** Same effect as food given by a player: growth for a piglet, love for an adult. */
	void feedFromTrough() {
		troughReadyAt = level().getGameTime() + TROUGH_COOLDOWN;
		if (isBaby()) {
			ageUp(getSpeedUpSecondsWhenFeeding(-getAge()), true);
		} else {
			setInLove(null);
		}
	}

	@Nullable
	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
		PigEntity child = ModEntities.PIG.get().create(level);
		if (child != null) {
			child.setClimate(getClimate());
		}
		if (child != null && otherParent instanceof PigEntity other && isTamed() && other.isTamed()) {
			child.setTamed(true);
			child.setRate(DomesticationMath.childRate(getRate(), other.getRate(), OptionalInt.empty(),
				LivestockCraft.config().domestication().stepsGainedPerBirth(), STAGES));
		}
		return child;
	}

	// --- Domestication ---

	@Override
	protected List<Integer> stageThresholds() {
		return STAGES;
	}

	@Override
	public Component getBreedName() {
		return Component.translatable("entity.livestockcraft.pig." + SKINS.get(getStage()));
	}

	@Override
	public ItemStack getPickResult() {
		return new ItemStack(ModItems.PIG_SPAWN_EGGS.get(getStage()).get());
	}

	public static CompoundTag createSpawnEggData(int rate, Climate climate) {
		CompoundTag tag = new CompoundTag();
		tag.putString(TAG_CLIMATE, climate.id());
		tag.putString("id", LivestockCraft.id("pig").toString());
		tag.putBoolean(TAG_TAMED, rate > 0);
		tag.putInt(TAG_RATE, rate);
		return tag;
	}

	@Override
	protected float breathTicks() {
		return isBaby() ? 73.34F : 86.96F;
	}

	@Override
	protected int standUpDuration() {
		return 19;
	}

	@Override
	protected SoundEvent getSleepSound() {
		return ModSounds.PIG_SLEEP.get();
	}

	@Override
	protected double zzzForward() {
		return isBaby() ? 0.3 : 0.6;
	}

	@Override
	protected double zzzUp() {
		return isBaby() ? 0.35 : 0.65;
	}

	@Override
	protected int bodyDustCount() {
		return 5;
	}

	/** Silent while asleep: the sleeping breath is played on the client instead. */
	@Nullable
	@Override
	protected SoundEvent getAmbientSound() {
		return isAsleep() ? null : SoundEvents.PIG_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.PIG_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.PIG_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		playSound(SoundEvents.PIG_STEP, 0.15F, 1.0F);
	}

	@Override
	protected boolean isHeadAnimated() {
		return super.isHeadAnimated() || entityData.get(DIGGING);
	}

	@Override
	protected boolean instantAction() {
		return entityData.get(DIGGING);
	}

	@Override
	protected @Nullable RawAnimation overridingAnimation() {
		return entityData.get(DIGGING) ? DIG : null;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		super.registerControllers(controllers);
		controllers.add(new AnimationController<>(this, "snout", 0, state -> {
			var controller = state.getController();
			if (movingSnout && (isHeadAnimated() || controller.hasAnimationFinished())) {
				controller.forceAnimationReset();
				movingSnout = false;
				nextSnoutTick = -1;
			}
			if (isHeadAnimated()) {
				nextSnoutTick = -1;
				return PlayState.STOP;
			}
			if (nextSnoutTick < 0) {
				nextSnoutTick = tickCount + 100 + random.nextInt(141);
			}
			if (tickCount < nextSnoutTick) {
				return PlayState.STOP;
			}
			movingSnout = true;
			return state.setAndContinue(SNOUT);
		}));
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("DigDelay", remaining);
		long troughWait = troughReadyAt - level().getGameTime();
		if (troughWait > 0) {
			tag.putInt(TAG_TROUGH_COOLDOWN, (int) troughWait);
		}
		// Commands and loot viewers can evaluate the table without Animal.shouldDropLoot().
		tag.putInt("PorkTier", isBaby() ? -1 : getRate() >= 75 ? 2 : getRate() >= 25 ? 1 : 0);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		remaining = tag.contains("DigDelay") ? tag.getInt("DigDelay") : -1;
		troughReadyAt = level().getGameTime() + Math.clamp(tag.getInt(TAG_TROUGH_COOLDOWN), 0, TROUGH_COOLDOWN);
	}

	private boolean suitableGround() {
		return onGround() && !isInWater() && level().getBiome(blockPosition()).is(BiomeTags.IS_FOREST)
			&& level().getBlockState(getOnPos()).is(ModTags.PIG_DIGGABLE);
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		if (tickCount % 20 == 0 && !isBaby() && getRate() >= 25 && !isLyingDown() && !isInHurry() && !isInLove() && suitableGround()) {
			if (remaining < 0) {
				remaining = LivestockCraft.config().pigs().nextDelay(getRate(), random::nextInt);
			}
			remaining = Math.max(0, remaining - 20);
		}
	}

	private final class DigGoal extends Goal {
		private static final int DURATION = 35;
		private int ticks;
		DigGoal() {
			setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			return remaining == 0 && !isBaby() && getRate() >= 25 && !isInLove() && !isLyingDown() && !isInHurry() && suitableGround();
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public boolean canContinueToUse() {
			return ticks < DURATION && hurtTime == 0 && !isInLove() && onGround();
		}

		@Override
		public void start() {
			ticks = 0;
			navigation.stop();
			entityData.set(DIGGING, true);
		}

		@Override
		public void stop() {
			entityData.set(DIGGING, false);
			if (remaining == 0) {
				remaining = 100;
			}
		}

		@Override
		public void tick() {
			ticks++;
			if (ticks % 10 != 0 && ticks != DURATION) {
				return;
			}
			ServerLevel world = (ServerLevel) level();
			Vec3 nose = position().add(Vec3.directionFromRotation(0, getYRot()).scale(0.65));
			if (ticks < DURATION) {
				world.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, world.getBlockState(getOnPos())), nose.x,
					nose.y + 0.1, nose.z, 6, 0.12, 0.08, 0.12, 0.04);
				playSound(SoundEvents.ROOTED_DIRT_HIT, 0.6F, 1.0F);
			} else if (canUse() && hurtTime == 0) {
				ItemEntity item = new ItemEntity(world, nose.x, nose.y + 0.1, nose.z,
					new ItemStack(random.nextBoolean() ? Items.BROWN_MUSHROOM : Items.RED_MUSHROOM));
				item.setDefaultPickUpDelay();
				world.addFreshEntity(item);
				remaining = -1;
			}
		}
	}
}
