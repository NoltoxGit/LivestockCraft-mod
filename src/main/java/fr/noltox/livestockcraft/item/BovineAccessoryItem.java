package fr.noltox.livestockcraft.item;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.accessory.AccessorySlot;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Cosmetic accessory worn by a tamed adult bovine in one of its {@link AccessorySlot}s.
 */
public class BovineAccessoryItem extends Item {

	private final AccessorySlot slot;
	private final ResourceLocation modelLocation;
	private final ResourceLocation textureLocation;

	public BovineAccessoryItem(AccessorySlot slot, String modelName, String textureName, Properties properties) {
		super(properties);
		this.slot = slot;
		this.modelLocation = LivestockCraft.id("geo/accessory/bovine/" + modelName + ".geo.json");
		this.textureLocation = LivestockCraft.id("textures/accessory/bovine/" + textureName + ".png");
	}

	public BovineAccessoryItem(AccessorySlot slot, String assetName, Properties properties) {
		this(slot, assetName, assetName, properties);
	}

	public AccessorySlot slot() {
		return slot;
	}

	public ResourceLocation modelLocation() {
		return modelLocation;
	}

	public ResourceLocation textureLocation() {
		return textureLocation;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, context, tooltip, flag);
		tooltip.add(Component.translatable("livestockcraft.accessory.tooltip.slot",
			Component.translatable(slot.translationKey())).withStyle(ChatFormatting.GRAY));
	}
}
