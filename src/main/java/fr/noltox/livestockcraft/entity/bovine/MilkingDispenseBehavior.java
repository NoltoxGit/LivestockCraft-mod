package fr.noltox.livestockcraft.entity.bovine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;

/**
 * Empty bucket dispenser behavior: milks the first milkable bovine in front of the dispenser, and otherwise does what
 * the previous behavior did (picking up water or lava), so existing farms keep working.
 */
public final class MilkingDispenseBehavior implements DispenseItemBehavior {

	private final DispenseItemBehavior fallback;

	public MilkingDispenseBehavior(DispenseItemBehavior fallback) {
		this.fallback = fallback;
	}

	@Override
	public ItemStack dispense(BlockSource source, ItemStack stack) {
		BlockPos front = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
		for (BovineEntity bovine : source.level().getEntitiesOfClass(BovineEntity.class, new AABB(front),
			EntitySelector.NO_SPECTATORS)) {
			Item milk = bovine.tryMilk();
			if (milk != null) {
				source.level().gameEvent(null, GameEvent.FLUID_PICKUP, front);
				return new DefaultDispenseItemBehavior() {
					@Override
					protected ItemStack execute(BlockSource blockSource, ItemStack bucket) {
						return consumeWithRemainder(blockSource, bucket, milk.getDefaultInstance());
					}
				}.dispense(source, stack);
			}
		}
		return fallback.dispense(source, stack);
	}
}
