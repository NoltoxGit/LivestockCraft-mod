package fr.noltox.livestockcraft.compat.ali;

import com.yanny.aci.tooltip.TooltipBuilder;
import com.yanny.ali.api.AliEntrypoint;
import com.yanny.ali.api.ICommonRegistry;
import com.yanny.ali.api.IPlugin;
import com.yanny.ali.api.IServerRegistry;
import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.entity.bovine.BovineBreedCondition;

/**
 * Advanced Loot Info plugin: found by the {@code ali} entrypoint on Fabric and by its annotation on NeoForge.
 */
@AliEntrypoint
public class LivestockCraftAliPlugin implements IPlugin {

	private static final String BREED_HEADING = "livestockcraft.ali.bovine_breed";

	@Override
	public String getModId() {
		return LivestockCraft.MOD_ID;
	}

	@Override
	public void registerCommon(ICommonRegistry registry) {
		registry.registerTranslationKey(BREED_HEADING);
	}

	@Override
	public void registerServer(IServerRegistry registry) {
		registry.registerConditionTooltip(BovineBreedCondition.class, (utils, condition) -> TooltipBuilder.array(
			lines -> BreedNameKeys.of(condition.breeds()).forEach(key -> lines.add(TooltipBuilder.value(TooltipBuilder.translate(key)))),
			new TooltipBuilder.MultiKey(BREED_HEADING, BREED_HEADING)));
	}
}
