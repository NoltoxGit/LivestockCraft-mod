package fr.noltox.livestockcraft.item;

import fr.noltox.livestockcraft.block.MilkCanBlock;
import fr.noltox.livestockcraft.block.MilkCanContents;
import fr.noltox.livestockcraft.block.MilkType;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.Block;

/** Milk Can item: its block state component carries the milk of a broken can, shown in the tooltip. */
public class MilkCanItem extends BlockItem {

	public MilkCanItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		BlockItemStateProperties state = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
		MilkType milk = state.get(MilkCanBlock.MILK);
		Integer level = state.get(MilkCanBlock.LEVEL);
		tooltip.add(contentsLine(milk == null ? MilkType.EMPTY : milk, level == null ? 0 : level).withStyle(ChatFormatting.GRAY));
	}

	/** {@code Empty}, or the milk and its amount, e.g. {@code Alpine Milk: 3/8 buckets}. Also shown by Jade. */
	public static MutableComponent contentsLine(MilkType milk, int level) {
		if (milk == MilkType.EMPTY || level <= 0) {
			return Component.translatable("livestockcraft.milk_can.empty");
		}
		return Component.translatable("livestockcraft.milk_can.contents",
			Component.translatable("livestockcraft.milk." + milk.getSerializedName()), level, MilkCanContents.CAPACITY);
	}
}
