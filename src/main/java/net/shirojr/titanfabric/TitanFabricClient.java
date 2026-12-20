package net.shirojr.titanfabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.WritableRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.shirojr.titanfabric.color.TitanFabricColorProviders;
import net.shirojr.titanfabric.entity.client.ArrowItemRenderer;
import net.shirojr.titanfabric.entity.client.SpearEntityRenderer;
import net.shirojr.titanfabric.event.TitanFabricEvents;
import net.shirojr.titanfabric.init.TitanFabricBlocks;
import net.shirojr.titanfabric.init.TitanFabricEntities;
import net.shirojr.titanfabric.network.TitanFabricS2CNetworking;
import net.shirojr.titanfabric.render.model.TitanItemModelVariants;
import net.shirojr.titanfabric.render.model.OverpoweredBookModelProperty;
import net.shirojr.titanfabric.init.TitanFabricScreenHandlers;
import net.shirojr.titanfabric.screen.custom.BackPackItemScreen;
import net.shirojr.titanfabric.screen.custom.DiamondFurnaceScreen;
import net.shirojr.titanfabric.screen.custom.ExtendedInventoryScreen;
import net.shirojr.titanfabric.util.TitanFabricKeyBinds;

import java.util.List;

@Environment(EnvType.CLIENT)
public class TitanFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        TitanFabricEvents.registerClientEvents();
        TitanFabricKeyBinds.register();
        TitanFabricColorProviders.register();
        TitanItemModelVariants.register();
        OverpoweredBookModelProperty.register();

        TitanFabricS2CNetworking.initialize();

        @SuppressWarnings("unchecked")
        WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> menuScreens =
                (WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN;
        MenuScreens.register(menuScreens, TitanFabricScreenHandlers.BACKPACK_ITEM_SMALL_SCREEN_HANDLER, BackPackItemScreen::new);
        MenuScreens.register(menuScreens, TitanFabricScreenHandlers.BACKPACK_ITEM_MEDIUM_SCREEN_HANDLER, BackPackItemScreen::new);
        MenuScreens.register(menuScreens, TitanFabricScreenHandlers.BACKPACK_ITEM_BIG_SCREEN_HANDLER, BackPackItemScreen::new);
        MenuScreens.register(menuScreens, TitanFabricScreenHandlers.POTION_BUNDLE_SCREEN_HANDLER, BackPackItemScreen::new);
        MenuScreens.register(menuScreens, TitanFabricScreenHandlers.EXTENDED_INVENTORY, ExtendedInventoryScreen::new);
        MenuScreens.register(menuScreens, TitanFabricScreenHandlers.DIAMOND_FURNACE_SCREEN_HANDLER, DiamondFurnaceScreen::new);

        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, TitanFabricEntities.ARROW_ITEM, ArrowItemRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, TitanFabricEntities.CITRIN_STAR, ThrownItemRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, TitanFabricEntities.SPEAR, SpearEntityRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, TitanFabricEntities.BARREL_BOMB, TntRenderer::new);
    }
}
