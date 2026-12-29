package fr.noltox.livestockcraft.compat.jade;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.block.EggLayingBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IPluginConfig;

/** Sends only the counts and item IDs needed for the egg tooltip. */
public enum ChickenEggsJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
	INSTANCE;

	private static final ResourceLocation UID = LivestockCraft.id("chicken_eggs");
	private static final String EGG_DATA = UID.toString();
	private static final String CAPACITY = "Capacity";
	private static final String TOTAL = "Total";
	private static final String EGGS = "Eggs";

	@Override
	public void appendServerData(CompoundTag data, BlockAccessor accessor) {
		if (accessor.getBlockEntity() instanceof EggLayingBlockEntity site) {
			CompoundTag contents = new CompoundTag();
			contents.putInt(CAPACITY, site.getCapacity());
			contents.putInt(TOTAL, site.getEggCount());
			CompoundTag eggs = new CompoundTag();
			for (ItemStack stack : site.getEggs()) {
				eggs.putInt(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(), stack.getCount());
			}
			contents.put(EGGS, eggs);
			data.put(EGG_DATA, contents);
		}
	}

	@Override
	public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
		CompoundTag data = accessor.getServerData();
		if (!data.contains(EGG_DATA, Tag.TAG_COMPOUND)) {
			return;
		}
		CompoundTag contents = data.getCompound(EGG_DATA);
		tooltip.remove(JadeIds.UNIVERSAL_ITEM_STORAGE);
		tooltip.add(Component.translatable("tooltip.livestockcraft.chicken_eggs", contents.getInt(TOTAL), contents.getInt(CAPACITY)));
		CompoundTag eggs = contents.getCompound(EGGS);
		for (String key : eggs.getAllKeys().stream().sorted().toList()) {
			ResourceLocation id = ResourceLocation.tryParse(key);
			if (id != null && BuiltInRegistries.ITEM.containsKey(id)) {
				tooltip.add(Component.translatable("tooltip.livestockcraft.chicken_egg_type", eggs.getInt(key),
					BuiltInRegistries.ITEM.get(id).getDescription()));
			}
		}
	}

	@Override
	public int getDefaultPriority() {
		// Jade adds the generic inventory preview at priority 1000.
		return 1001;
	}

	@Override
	public ResourceLocation getUid() {
		return UID;
	}
}
