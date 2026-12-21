package fr.noltox.livestockcraft.platform.neoforge;

//? if neoforge {

/*import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.registry.ModBlockEntities;
import fr.noltox.livestockcraft.registry.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;

@Mod(LivestockCraft.MOD_ID)
public class NeoforgeEntrypoint {

	public NeoforgeEntrypoint(IEventBus modBus) {
		LivestockCraft.onInitialize();
		((NeoforgePlatform) LivestockCraft.xplat()).bind(modBus);
		modBus.addListener(RegisterCapabilitiesEvent.class, NeoforgeEntrypoint::registerMilkFluid);
		modBus.addListener(RegisterCapabilitiesEvent.class, NeoforgeEntrypoint::registerMeatGrinderItems);
	}

	// Vanilla hoppers fall back to the Container interface, but modded pipes only look for this capability.
	private static void registerMeatGrinderItems(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.MEAT_GRINDER.get(), SidedInvWrapper::new);
		event.registerBlockEntity(
			Capabilities.ItemHandler.BLOCK, ModBlockEntities.ELECTRIC_MEAT_GRINDER.get(), SidedInvWrapper::new);
	}

	// When a mod enables NeoForge's milk fluid, NeoForge only lets the vanilla milk bucket hold it. Our buckets get the
	// same handler, so tanks, basins and machines take cold and warm milk too.
	private static void registerMilkFluid(RegisterCapabilitiesEvent event) {
		if (NeoForgeMod.MILK.isBound()) {
			event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> new FluidBucketWrapper(stack),
				ModItems.ALPINE_MILK_BUCKET.get(), ModItems.ZEBU_MILK_BUCKET.get());
		}
	}
}
*///?}
