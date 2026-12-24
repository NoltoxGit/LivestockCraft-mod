package fr.noltox.livestockcraft.entity.bovine;

import fr.noltox.livestockcraft.LivestockCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;

import java.util.EnumSet;

/**
 * A bovine standing on a grass block sometimes stops to graze, like the vanilla sheep's EatBlockGoal: halfway
 * through, the grass block turns to dirt. Grass spreads back over time. The block is left untouched when the
 * {@code mobGriefing} game rule is off.
 */
public final class GrazeGoal extends Goal {

	private final BovineEntity bovine;
	private final int durationTicks;
	private final int biteTick;
	private final int chance;
	private int ticks;

	/**
	 * @param durationTicks length of the graze, the length of its animation
	 * @param biteTick      tick of the graze at which the grass is eaten
	 * @param chance        one chance in this many, per tick, to start grazing
	 */
	public GrazeGoal(BovineEntity bovine, int durationTicks, int biteTick, int chance) {
		this.bovine = bovine;
		this.durationTicks = durationTicks;
		this.biteTick = biteTick;
		this.chance = chance;
		setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
	}

	@Override
	public boolean canUse() {
		return !bovine.isInRodeo()
			&& bovine.getRandom().nextInt(reducedTickDelay(chance)) == 0
			&& bovine.onGround()
			&& isGrass(grassPos());
	}

	@Override
	public boolean canContinueToUse() {
		return ticks < durationTicks;
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		ticks = 0;
		bovine.getNavigation().stop();
		bovine.setGrazing(true);
	}

	@Override
	public void stop() {
		bovine.setGrazing(false);
	}

	@Override
	public void tick() {
		ticks++;
		if (ticks == biteTick) {
			eatGrass();
		}
	}

	private BlockPos grassPos() {
		return bovine.blockPosition().below();
	}

	private boolean isGrass(BlockPos pos) {
		return bovine.level().getBlockState(pos).is(Blocks.GRASS_BLOCK);
	}

	private void eatGrass() {
		Level level = bovine.level();
		BlockPos pos = grassPos();
		if (!isGrass(pos)) {
			return;
		}
		// Same effect as a sheep eating grass: block break particles and sound, then dirt. Like the sheep, the
		// bovine still eats (and regrows its coat) when mob griefing is off.
		if (LivestockCraft.xplat().canMobGrief(level, bovine)) {
			level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(Blocks.GRASS_BLOCK.defaultBlockState()));
			level.setBlock(pos, Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS);
		}
		bovine.ate();
	}
}
