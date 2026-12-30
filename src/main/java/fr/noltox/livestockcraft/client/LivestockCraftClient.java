package fr.noltox.livestockcraft.client;

import fr.noltox.livestockcraft.client.particle.SleepZzzParticle;
import fr.noltox.livestockcraft.client.render.bovine.BovineRenderer;
import fr.noltox.livestockcraft.client.render.block.ElectricMeatGrinderModel;
import fr.noltox.livestockcraft.client.render.block.MeatGrinderRenderer;
import fr.noltox.livestockcraft.client.render.block.MilkCanRenderer;
import fr.noltox.livestockcraft.client.render.chicken.ChickenRenderer;
import fr.noltox.livestockcraft.item.PassportItem;
import fr.noltox.livestockcraft.registry.ModBlockEntities;
import fr.noltox.livestockcraft.registry.ModEntities;
import fr.noltox.livestockcraft.registry.ModItems;
import fr.noltox.livestockcraft.registry.ModMenus;
import fr.noltox.livestockcraft.registry.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import java.util.function.Function;

/** Client-only setup shared by both loaders. Never referenced from common code. */
public final class LivestockCraftClient {

	private LivestockCraftClient() {
	}

	/** Loader hook for entity renderer registration. */
	public interface RendererRegistrar {
		<T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider);
	}

	/** Loader hook for block entity renderer registration. */
	public interface BlockEntityRendererRegistrar {
		<T extends BlockEntity> void register(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T> provider);
	}

	/** Loader hook for particle provider registration, for particles whose sprites come from a JSON file. */
	public interface ParticleRegistrar {
		void register(SimpleParticleType type, Function<SpriteSet, ParticleProvider<SimpleParticleType>> provider);
	}

	/** Loader hook for menu screen registration. */
	public interface MenuScreenRegistrar {
		<M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(
			MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> constructor);
	}

	/** Client setup shared by both loaders, called once from the client entrypoint. */
	@SuppressWarnings("PMD.CompareObjectsWithEquals") // Match the exact stack being used, as the goat horn does.
	public static void init() {
		PassportItem.setScreenOpener(animal -> Minecraft.getInstance().setScreen(new PassportScreen(animal)));
		ItemProperties.register(ModItems.BOVINE_HORN.get(), ResourceLocation.withDefaultNamespace("tooting"),
			(stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
	}

	public static void registerRenderers(RendererRegistrar registrar) {
		registrar.register(ModEntities.BOVINE.get(), BovineRenderer::new);
		registrar.register(ModEntities.PIG.get(), fr.noltox.livestockcraft.client.render.pig.PigRenderer::new);
		registrar.register(ModEntities.CHICKEN.get(), ChickenRenderer::new);
	}

	public static void registerBlockEntityRenderers(BlockEntityRendererRegistrar registrar) {
		registrar.register(ModBlockEntities.MEAT_GRINDER.get(), MeatGrinderRenderer::new);
		registrar.register(ModBlockEntities.ELECTRIC_MEAT_GRINDER.get(),
			context -> new GeoBlockRenderer<>(new ElectricMeatGrinderModel()));
		registrar.register(ModBlockEntities.MILK_CAN.get(), MilkCanRenderer::new);
	}

	public static void registerParticles(ParticleRegistrar registrar) {
		registrar.register(ModParticles.SLEEP_ZZZ.get(), SleepZzzParticle.Provider::new);
	}

	public static void registerMenuScreens(MenuScreenRegistrar registrar) {
		registrar.register(ModMenus.BOVINE_INVENTORY.get(), BovineInventoryScreen::new);
	}
}
