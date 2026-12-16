package fr.noltox.livestockcraft.block;

import fr.noltox.livestockcraft.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Lets GeckoLib render the Milk Can. It holds no data: the milk lives in the block state. */
public class MilkCanBlockEntity extends BlockEntity implements GeoBlockEntity {

	private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

	public MilkCanBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.MILK_CAN.get(), pos, state);
	}

	/** The can does not move. */
	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		// No animation.
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return geoCache;
	}
}
