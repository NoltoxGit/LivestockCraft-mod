package fr.noltox.livestockcraft.entity.bovine;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.network.ModNetworking;
import fr.noltox.livestockcraft.network.RodeoSyncPayload;
import fr.noltox.livestockcraft.registry.ModCriteria;
import fr.noltox.livestockcraft.rodeo.RodeoPrompt;
import fr.noltox.livestockcraft.rodeo.RodeoSession;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.IntUnaryOperator;

/**
 * Server side state of a bovine's rodeo ride: the session, its rider, and the love time paused while riding. Only the
 * "in rodeo" flag and the best record are synced, by {@link BovineEntity}.
 */
final class BovineRodeoRide {

	private static final int SYNC_INTERVAL_TICKS = 10;

	private final BovineEntity bovine;
	/** Never persisted across saves. */
	private Optional<Active> active = Optional.empty();
	/** Remaining love ticks saved while breeding is paused during the ride. */
	private int pausedInLoveTime;
	/** Guards {@link #onPassengerRemoved} while the ride itself dismounts the rider. */
	private boolean ending;

	private static final class Active {
		final RodeoSession session;
		final ServerPlayer rider;
		final IntUnaryOperator randomInt;
		int syncCooldown = SYNC_INTERVAL_TICKS;

		Active(BovineEntity bovine, ServerPlayer rider) {
			randomInt = bovine.getRandom()::nextInt;
			session = new RodeoSession(bovine.getRate(), LivestockCraft.config().rodeo().difficultyMultiplier(), randomInt);
			this.rider = rider;
		}
	}

	BovineRodeoRide(BovineEntity bovine) {
		this.bovine = bovine;
	}

	int pausedInLoveTime() {
		return pausedInLoveTime;
	}

	/** Starts a ride with {@code player} mounted. The caller checks that the bovine can be ridden. */
	void start(ServerPlayer player) {
		if (!player.startRiding(bovine)) {
			return;
		}
		if (bovine.getInLoveTime() > 0) {
			pausedInLoveTime = bovine.getInLoveTime();
			bovine.setInLoveTime(0);
		}
		bovine.calmForRodeo();
		Active ride = new Active(bovine, player);
		active = Optional.of(ride);
		bovine.setInRodeo(true);
		bovine.playSound(SoundEvents.LEASH_KNOT_PLACE, 1.0F, 1.0F);
		bovine.playSound(SoundEvents.COW_AMBIENT, 0.8F, 0.7F);
		sync(ride, RodeoSyncPayload.EVENT_UPDATE);
	}

	/** Processes one movement key press received from {@code player}. */
	void handleInput(ServerPlayer player, RodeoPrompt prompt) {
		Optional<Active> ride = riddenBy(player);
		if (ride.isEmpty()) {
			return;
		}
		Active current = ride.get();
		switch (current.session.handleInput(prompt, current.randomInt)) {
			case HIT -> sync(current, RodeoSyncPayload.EVENT_HIT);
			case MISS -> miss(current);
			case BUCKED -> endBucked(current);
			default -> { }
		}
	}

	/** Ends the ride at once when {@code player} disconnects, so they reconnect safely dismounted. */
	void cancelForDisconnect(ServerPlayer player) {
		if (riddenBy(player).isPresent()) {
			cancel(false);
		} else if (Objects.equals(player.getVehicle(), bovine)) {
			player.stopRiding();
		}
	}

	void tick() {
		if (!bovine.isInRodeo()) {
			// Safeguard after an unexpected server stop/crash: players reconnecting onto a bovine are dismounted.
			if (bovine.isVehicle()) {
				for (Entity passenger : List.copyOf(bovine.getPassengers())) {
					if (passenger instanceof Player) {
						passenger.stopRiding();
					}
				}
			}
			return;
		}
		if (active.isEmpty()) {
			cancel(true);
			return;
		}
		Active ride = active.get();
		ServerPlayer rider = ride.rider;
		if (!rider.isAlive() || rider.hasDisconnected() || !Objects.equals(rider.getVehicle(), bovine)) {
			cancel(true);
			return;
		}
		RodeoSession.Outcome outcome = ride.session.tick(ride.randomInt);
		if (outcome == RodeoSession.Outcome.BUCKED) {
			endBucked(ride);
		} else if (outcome == RodeoSession.Outcome.TIMEOUT) {
			miss(ride);
		} else if (--ride.syncCooldown <= 0) {
			sync(ride, RodeoSyncPayload.EVENT_UPDATE);
		}
	}

	/** Called after {@code passenger} left the bovine: a rider who gets off by themselves cancels the ride. */
	void onPassengerRemoved(Entity passenger) {
		if (!ending && riddenBy(passenger).isPresent()) {
			cancel(true);
		}
	}

	/** Ends the ride without a score, e.g. when the bovine dies or is removed. */
	void cancel(boolean notifyClient) {
		Optional<ServerPlayer> rider = stop();
		try {
			rider.ifPresent(player -> {
				if (notifyClient && !player.hasDisconnected()) {
					ModNetworking.sendRodeoSync(player, RodeoSyncPayload.endCancelled(bovine.getId()));
					bovine.playSound(SoundEvents.LEASH_KNOT_BREAK, 0.8F, 1.0F);
				}
				dismount(player);
			});
		} finally {
			ending = false;
		}
	}

	private Optional<Active> riddenBy(Entity passenger) {
		return bovine.isInRodeo() ? active.filter(ride -> Objects.equals(passenger, ride.rider)) : Optional.empty();
	}

	private void miss(Active ride) {
		bovine.rodeoJolt();
		bovine.playSound(SoundEvents.COW_HURT, 0.65F, 0.7F);
		sync(ride, RodeoSyncPayload.EVENT_MISS);
	}

	/** Sends the ride state to the rider and restarts the periodic update countdown. */
	private void sync(Active ride, byte event) {
		RodeoSession session = ride.session;
		ModNetworking.sendRodeoSync(ride.rider, RodeoSyncPayload.update(event, bovine.getId(), session.elapsedMs(),
			bovine.getBestRodeoTimeMs(), (float) session.grip(), (float) session.gripDrainPerSec(),
			session.currentPrompt().id(), session.promptWindowMs(), session.promptRemainingMs(), session.combo()));
		ride.syncCooldown = SYNC_INTERVAL_TICKS;
	}

	/** The rider was thrown off: keeps the record and launches the rider away. */
	private void endBucked(Active ride) {
		int elapsedMs = ride.session.elapsedMs();
		boolean newRecord = elapsedMs > bovine.getBestRodeoTimeMs();
		if (newRecord) {
			bovine.setBestRodeoTimeMs(elapsedMs);
			bovine.setBestRodeoPlayer(ride.rider.getScoreboardName());
		}
		Optional<ServerPlayer> rider = stop();
		try {
			rider.ifPresent(player -> {
				if (!player.hasDisconnected()) {
					ModNetworking.sendRodeoSync(player,
						RodeoSyncPayload.endBucked(bovine.getId(), elapsedMs, bovine.getBestRodeoTimeMs(), newRecord));
					ModCriteria.RODEO_RIDE.get().trigger(player, elapsedMs);
				}
				dismount(player);
				float rad = bovine.yBodyRot * Mth.DEG_TO_RAD;
				player.setDeltaMovement(Mth.sin(rad) * 0.55, 0.50, -Mth.cos(rad) * 0.55);
				player.hurtMarked = true;
			});
		} finally {
			ending = false;
		}
		bovine.playSound(SoundEvents.COW_HURT, 0.5F, 0.65F);
		if (bovine.level() instanceof ServerLevel server) {
			server.sendParticles(newRecord ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.CLOUD,
				bovine.getX(), bovine.getY() + 1.4, bovine.getZ(), 14, 0.5, 0.4, 0.5, 0.08);
		}
	}

	/**
	 * Clears the ride, unsets the synced flag and gives back the paused love time. Sets {@link #ending}: the caller
	 * resets it once the rider is dismounted.
	 */
	private Optional<ServerPlayer> stop() {
		Optional<ServerPlayer> rider = active.map(ride -> ride.rider);
		active = Optional.empty();
		ending = true;
		bovine.setInRodeo(false);
		if (pausedInLoveTime > 0) {
			bovine.setInLoveTime(pausedInLoveTime);
			pausedInLoveTime = 0;
		}
		return rider;
	}

	private void dismount(ServerPlayer player) {
		if (Objects.equals(player.getVehicle(), bovine)) {
			player.stopRiding();
		}
		player.resetFallDistance();
	}
}
