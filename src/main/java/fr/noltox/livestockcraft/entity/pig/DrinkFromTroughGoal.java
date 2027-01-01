package fr.noltox.livestockcraft.entity.pig;

import fr.noltox.livestockcraft.block.PigTroughBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

/** Sends a hungry tamed pig to the closest reachable trough with milk, where it drinks one bucket. */
final class DrinkFromTroughGoal extends Goal {
	private static final int SEARCH_RADIUS = 10;
	private static final int SEARCH_HEIGHT = 2;
	/** Short enough for a second pig to arrive while the first one is still in love (30 s). */
	private static final int SEARCH_INTERVAL = 100;
	private static final int DRINK_TICKS = 40;
	private static final int SOUND_INTERVAL = 10;
	/** From the center of the pig to the center of the trough, both almost a block wide. */
	private static final double REACH = 1.5;

	private final PigEntity pig;
	private final double speed;
	private BlockPos trough = BlockPos.ZERO;
	private int nextSearch;
	private int drinkTicks;
	private boolean finished;

	DrinkFromTroughGoal(PigEntity pig, double speed) {
		this.pig = pig;
		this.speed = speed;
		setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		if (pig.tickCount < nextSearch) {
			return false;
		}
		nextSearch = pig.tickCount + SEARCH_INTERVAL + pig.getRandom().nextInt(SEARCH_INTERVAL / 2);
		return pig.onGround() && pig.wantsTrough() && findTrough();
	}

	private boolean findTrough() {
		BlockPos origin = pig.blockPosition();
		Set<BlockPos> troughs = new HashSet<>();
		for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-SEARCH_RADIUS, -SEARCH_HEIGHT, -SEARCH_RADIUS),
			origin.offset(SEARCH_RADIUS, SEARCH_HEIGHT, SEARCH_RADIUS))) {
			if (PigTroughBlock.hasMilk(pig.level().getBlockState(pos))) {
				troughs.add(pos.immutable());
			}
		}
		// One search for all of them: a trough behind a fence does not hide one the pig can reach.
		Path path = pig.getNavigation().createPath(troughs, 1);
		if (path == null || !path.canReach()) {
			return false;
		}
		trough = path.getTarget();
		return pig.getNavigation().moveTo(path, speed);
	}

	@Override
	public boolean canContinueToUse() {
		return !finished && pig.canBeFedByTrough() && PigTroughBlock.hasMilk(pig.level().getBlockState(trough));
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		finished = false;
		drinkTicks = 0;
	}

	@Override
	public void stop() {
		pig.getNavigation().stop();
	}

	@Override
	public void tick() {
		pig.getLookControl().setLookAt(trough.getX() + 0.5, trough.getY() + 0.5, trough.getZ() + 0.5);
		if (!pig.getNavigation().isDone()) {
			return;
		}
		if (!trough.closerToCenterThan(pig.position().add(0.0, 0.5, 0.0), REACH)) {
			// Crowded out by other pigs, or pushed away: search again later.
			finished = true;
			return;
		}
		drinkTicks++;
		if (drinkTicks % SOUND_INTERVAL == 0) {
			pig.playSound(SoundEvents.GENERIC_DRINK, 0.5F, 0.9F + pig.getRandom().nextFloat() * 0.2F);
		}
		// Not >=: a finished goal can tick once more, which would drink a second bucket.
		if (drinkTicks == DRINK_TICKS) {
			finished = true;
			if (pig.level() instanceof ServerLevel level && PigTroughBlock.drink(level, trough)) {
				pig.feedFromTrough();
			}
		}
	}
}
