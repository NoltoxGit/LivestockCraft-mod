package fr.noltox.livestockcraft.entity.chicken;

import fr.noltox.livestockcraft.block.EggLayingBlock;
import fr.noltox.livestockcraft.block.EggLayingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

/** Sends a hen with an egg ready to the nearest reachable nest or coop in loaded chunks. */
final class FindLayingSiteGoal extends Goal {
	private static final int SEARCH_RADIUS = 16;
	private static final int RECHECK_TICKS = 10;
	private static final double SPEED = 1.1;
	/** Match the navigation waypoint tolerance of a chicken with width 0.4. */
	private static final double ENTRY_TOLERANCE = 0.55;

	private final ChickenEntity chicken;
	private Optional<LayingRoute> route = Optional.empty();
	private Optional<NestVisit> nestVisit = Optional.empty();
	private long nextCheck;

	FindLayingSiteGoal(ChickenEntity chicken) {
		this.chicken = chicken;
		setFlags(EnumSet.of(Flag.MOVE));
	}

	@Override
	public boolean canUse() {
		return chicken.isReadyForLayingSite() && canNavigate();
	}

	@Override
	public boolean canContinueToUse() {
		return route.isPresent() && chicken.isReadyForLayingSite();
	}

	@Override
	public void start() {
		if (chicken.level() instanceof ServerLevel level) {
			findRoute(level, null);
		}
	}

	@Override
	public void stop() {
		nestVisit.ifPresent(visit -> visit.site().cancelNestVisit(visit.readyAt()));
		nestVisit = Optional.empty();
		route = Optional.empty();
		chicken.getNavigation().stop();
	}

	@Override
	public void tick() {
		if (route.isEmpty() || !(chicken.level() instanceof ServerLevel level)) {
			return;
		}
		LayingRoute current = route.get();
		BlockPos sitePos = current.site();
		BlockPos approachPos = current.approach();
		boolean arrived = isAtEntrance(approachPos);
		long now = level.getGameTime();
		if (nestVisit.isPresent()) {
			tickNestVisit(level, arrived);
			return;
		}
		if (!arrived && !chicken.getNavigation().isDone() && now < nextCheck) {
			return;
		}
		nextCheck = now + RECHECK_TICKS;
		ItemStack egg = new ItemStack(chicken.eggItem());
		if (level.hasChunkAt(sitePos) && level.getBlockEntity(sitePos) instanceof EggLayingBlockEntity site
			&& getApproach(site).equals(approachPos) && isAvailable(level, site, egg)) {
			if (arrived && enterSite(site, egg, now)) {
				return;
			}
			if (!arrived && !chicken.getNavigation().isDone()) {
				return;
			}
		}
		if (canNavigate()) {
			findRoute(level, sitePos);
		} else {
			stop();
		}
	}

	private boolean enterSite(EggLayingBlockEntity site, ItemStack egg, long now) {
		if (EggLayingBlock.isCoop(site.getBlockState())) {
			if (!site.tryEnter(chicken, egg)) {
				return false;
			}
			stop();
			return true;
		}
		long readyAt = now + EggLayingBlockEntity.LAY_INTERVAL;
		if (!site.reserveNest(chicken, egg, readyAt)) {
			return false;
		}
		chicken.getNavigation().stop();
		chicken.extendEggSearchDeadline(readyAt + RECHECK_TICKS);
		nestVisit = Optional.of(new NestVisit(site, readyAt));
		return true;
	}

	private void tickNestVisit(ServerLevel level, boolean arrived) {
		NestVisit visit = nestVisit.orElseThrow();
		EggLayingBlockEntity site = visit.site();
		if (!arrived || site.isRemoved()) {
			stop();
		} else if (level.getGameTime() >= visit.readyAt()) {
			if (EggLayingBlock.canAccess(level, site.getBlockPos(), site.getBlockState(), chicken)
				&& site.finishNestVisit(level, new ItemStack(chicken.eggItem()), visit.readyAt())) {
				chicken.resetEggTimer();
			}
			stop();
		}
	}

	private boolean canNavigate() {
		// Ground navigation cannot find a route while the hen is falling.
		return chicken.onGround() || chicken.isInLiquid();
	}

	private boolean isAtEntrance(BlockPos pos) {
		double dx = chicken.getX() - (pos.getX() + 0.5);
		double dz = chicken.getZ() - (pos.getZ() + 0.5);
		return Math.abs(dx) <= ENTRY_TOLERANCE && Math.abs(dz) <= ENTRY_TOLERANCE
			&& Math.abs(chicken.getY() - pos.getY()) < 0.75;
	}

	private void findRoute(ServerLevel level, @Nullable BlockPos rejected) {
		stop();
		ItemStack egg = new ItemStack(chicken.eggItem());
		Vec3 origin = chicken.position().add(0.0, 0.5, 0.0);
		List<EggLayingBlockEntity> sites = findCandidates(level, origin, rejected, egg);
		sites.sort(Comparator.comparingDouble(site -> site.getBlockPos().distToCenterSqr(origin)));
		for (EggLayingBlockEntity site : sites) {
			BlockPos destination = getApproach(site);
			if (isAtEntrance(destination) || startPath(destination)) {
				route = Optional.of(new LayingRoute(site.getBlockPos(), destination));
				nextCheck = level.getGameTime() + RECHECK_TICKS;
				return;
			}
		}
		chicken.layEggOnGround();
	}

	private boolean startPath(BlockPos destination) {
		Path path = chicken.getNavigation().createPath(destination, 0, SEARCH_RADIUS * 2);
		return path != null && path.canReach() && chicken.getNavigation().moveTo(path, SPEED);
	}

	private static BlockPos getApproach(EggLayingBlockEntity site) {
		// A nest is a thin mat: walk onto it. A coop is entered from the block in front of it.
		return EggLayingBlock.isCoop(site.getBlockState())
			? EggLayingBlock.getEntrance(site.getBlockPos(), site.getBlockState()) : site.getBlockPos();
	}

	private List<EggLayingBlockEntity> findCandidates(ServerLevel level, Vec3 origin, @Nullable BlockPos rejected, ItemStack egg) {
		List<EggLayingBlockEntity> sites = new ArrayList<>();
		BlockPos originBlock = chicken.blockPosition();
		int minChunkX = SectionPos.blockToSectionCoord(originBlock.getX() - SEARCH_RADIUS);
		int maxChunkX = SectionPos.blockToSectionCoord(originBlock.getX() + SEARCH_RADIUS);
		int minChunkZ = SectionPos.blockToSectionCoord(originBlock.getZ() - SEARCH_RADIUS);
		int maxChunkZ = SectionPos.blockToSectionCoord(originBlock.getZ() + SEARCH_RADIUS);
		for (int x = minChunkX; x <= maxChunkX; x++) {
			for (int z = minChunkZ; z <= maxChunkZ; z++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
				if (chunk == null) {
					continue;
				}
				for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
					BlockPos pos = blockEntity.getBlockPos();
					if (blockEntity instanceof EggLayingBlockEntity site && !pos.equals(rejected)
						&& pos.distToCenterSqr(origin) <= SEARCH_RADIUS * SEARCH_RADIUS && isAvailable(level, site, egg)) {
						sites.add(site);
					}
				}
			}
		}
		return sites;
	}

	private boolean isAvailable(ServerLevel level, EggLayingBlockEntity site, ItemStack egg) {
		return !site.isRemoved() && site.isAvailableFor(egg)
			&& EggLayingBlock.canAccess(level, site.getBlockPos(), site.getBlockState(), chicken);
	}

	private record LayingRoute(BlockPos site, BlockPos approach) {}

	private record NestVisit(EggLayingBlockEntity site, long readyAt) {}
}
