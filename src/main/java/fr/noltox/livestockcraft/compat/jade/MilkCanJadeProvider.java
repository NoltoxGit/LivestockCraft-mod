package fr.noltox.livestockcraft.compat.jade;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.block.MilkCanBlock;
import fr.noltox.livestockcraft.item.MilkCanItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Shows the milk and its amount when looking at a Milk Can; both are in the block state, so no server data. */
public enum MilkCanJadeProvider implements IBlockComponentProvider {
	INSTANCE;

	private static final ResourceLocation UID = LivestockCraft.id("milk_can");

	@Override
	public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
		BlockState state = accessor.getBlockState();
		tooltip.add(MilkCanItem.contentsLine(state.getValue(MilkCanBlock.MILK), state.getValue(MilkCanBlock.LEVEL)));
	}

	@Override
	public ResourceLocation getUid() {
		return UID;
	}
}
