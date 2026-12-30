package fr.noltox.livestockcraft.compat.jade;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.entity.pig.PigEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum PigJadeProvider implements IEntityComponentProvider {
	INSTANCE;

	private static final ResourceLocation UID = LivestockCraft.id("pig_domestication");

	@Override
	public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
		if (accessor.getEntity() instanceof PigEntity pig) {
			tooltip.add(Component.translatable("livestockcraft.passport.domestication", pig.getRate()));
		}
	}

	@Override
	public ResourceLocation getUid() {
		return UID;
	}
}
