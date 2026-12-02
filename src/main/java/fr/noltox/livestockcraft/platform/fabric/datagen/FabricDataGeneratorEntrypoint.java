package fr.noltox.livestockcraft.platform.fabric.datagen;

//? if fabric {
import fr.noltox.livestockcraft.registry.ModTags;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class FabricDataGeneratorEntrypoint implements DataGeneratorEntrypoint {

	@Override
	public void onInitializeDataGenerator(FabricDataGenerator generator) {
		FabricDataGenerator.Pack pack = generator.createPack();
		pack.addProvider(ItemTags::new);
	}

	private static class ItemTags extends FabricTagProvider.ItemTagProvider {

		ItemTags(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries);
		}

		@Override
		protected void addTags(HolderLookup.Provider registries) {
			getOrCreateTagBuilder(ModTags.BOVINE_TAMING_FOOD).add(Items.WHEAT);
			getOrCreateTagBuilder(ModTags.BOVINE_WILD_BREEDING_FOOD).add(Items.WHEAT_SEEDS);
		}
	}
}
//?}
