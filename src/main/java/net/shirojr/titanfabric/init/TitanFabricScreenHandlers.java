package net.shirojr.titanfabric.init;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.*;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.item.custom.misc.BackPackItem;
import net.shirojr.titanfabric.network.packet.BackPackScreenPacket;
import net.shirojr.titanfabric.network.packet.ExtendedInventoryOpenPacket;
import net.shirojr.titanfabric.screen.handler.BackPackItemScreenHandler;
import net.shirojr.titanfabric.screen.handler.DiamondFurnaceScreenHandler;
import net.shirojr.titanfabric.screen.handler.ExtendedInventoryScreenHandler;

public class TitanFabricScreenHandlers {
    public static MenuType<BackPackItemScreenHandler> BACKPACK_ITEM_SMALL_SCREEN_HANDLER =
            registerScreenHandler("backpack_item_small", new ExtendedScreenHandlerType<>(
                    (syncId, inventory, data) -> new BackPackItemScreenHandler(syncId, inventory, BackPackItem.Type.SMALL, data),
                    ItemStack.STREAM_CODEC
            ));

    public static MenuType<BackPackItemScreenHandler> BACKPACK_ITEM_MEDIUM_SCREEN_HANDLER =
            registerScreenHandler("backpack_item_medium", new ExtendedScreenHandlerType<>(
                    (syncId, inventory, data) -> new BackPackItemScreenHandler(syncId, inventory, BackPackItem.Type.MEDIUM, data),
                    ItemStack.STREAM_CODEC
            ));

    public static MenuType<BackPackItemScreenHandler> BACKPACK_ITEM_BIG_SCREEN_HANDLER =
            registerScreenHandler("backpack_item_big", new ExtendedScreenHandlerType<>(
                    (syncId, inventory, data) -> new BackPackItemScreenHandler(syncId, inventory, BackPackItem.Type.BIG, data),
                    ItemStack.STREAM_CODEC
            ));

    public static MenuType<BackPackItemScreenHandler> POTION_BUNDLE_SCREEN_HANDLER =
            registerScreenHandler("potion_bundle", new ExtendedScreenHandlerType<>(
                    (syncId, inventory, data) -> new BackPackItemScreenHandler(syncId, inventory, BackPackItem.Type.POTION, data),
                    ItemStack.STREAM_CODEC
            ));
    public static MenuType<ExtendedInventoryScreenHandler> EXTENDED_INVENTORY =
            registerScreenHandler("extended_inventory", new ExtendedScreenHandlerType<>(ExtendedInventoryScreenHandler::new, ExtendedInventoryOpenPacket.CODEC));
    public static final MenuType<DiamondFurnaceScreenHandler> DIAMOND_FURNACE_SCREEN_HANDLER = registerAbstract("diamond_furnace", DiamondFurnaceScreenHandler::new);

    private static <T extends AbstractContainerMenu> MenuType<T> registerAbstract(String id, MenuType.MenuSupplier<T> factory) {
        return Registry.register(BuiltInRegistries.MENU, TitanFabric.getId(id), new MenuType<>(factory, FeatureFlags.VANILLA_SET));
    }

    private static <T extends AbstractContainerMenu> MenuType<T> registerScreenHandler(String name, MenuType<T> screenHandlerType) {
        return Registry.register(BuiltInRegistries.MENU, TitanFabric.getId(name), screenHandlerType);
    }

    public static void initialize() {
        // static initialisation
    }
}
