package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.menu.BovineInventoryMenu;
import net.minecraft.world.inventory.MenuType;

import java.util.function.Supplier;

/** Mod menu types registered for both loaders. */
public final class ModMenus {

	public static final Supplier<MenuType<BovineInventoryMenu>> BOVINE_INVENTORY =
		LivestockCraft.xplat().registerEntityMenu("bovine_inventory", BovineInventoryMenu::fromNetwork);

	private ModMenus() {
	}

	/** Loads this class, which registers its menu types. */
	public static void init() {
		// Registration happens in the static initializers above.
	}
}
