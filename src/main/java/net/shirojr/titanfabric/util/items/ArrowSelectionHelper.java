package net.shirojr.titanfabric.util.items;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.item.custom.misc.BackPackItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class ArrowSelectionHelper {
    private ArrowSelectionHelper() {
    }

    public static List<ItemStack> findAllSupportedArrowStacks(Player player, SelectableArrow bowItem) {
        List<ItemStack> supported = new ArrayList<>();
        Predicate<ItemStack> isSupportedArrowStack = stack -> bowItem.titanFabric$supportedArrows().contains(stack.getItem());

        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (isSupportedArrowStack.test(stack)) {
                supported.add(stack);
                continue;
            }
            if (!(stack.getItem() instanceof BackPackItem bagItem)) continue;
            if (!bagItem.getBackpackType().equals(BackPackItem.Type.POTION)) continue;
            Container bagItemInventory = BackPackItem.getInventoryFromComponents(stack, BackPackItem.Type.POTION);
            for (int i = 0; i < bagItemInventory.getContainerSize(); i++) {
                ItemStack stackInBag = bagItemInventory.getItem(i);
                if (isSupportedArrowStack.test(stackInBag)) {
                    supported.add(stackInBag);
                }
            }
        }

        ItemStack offhandStack = player.getOffhandItem();
        if (offhandStack.getItem() instanceof BackPackItem bagItem && bagItem.getBackpackType().equals(BackPackItem.Type.POTION)) {
            Container bagItemInventory = BackPackItem.getInventoryFromComponents(offhandStack, BackPackItem.Type.POTION);
            for (int i = 0; i < bagItemInventory.getContainerSize(); i++) {
                ItemStack stackInBag = bagItemInventory.getItem(i);
                if (isSupportedArrowStack.test(stackInBag)) {
                    supported.add(stackInBag);
                }
            }
        }
        return supported;
    }

    public static void cleanUpProjectileSelection(Player user, ItemStack weaponStack) {
        if (!(weaponStack.getItem() instanceof SelectableArrow selectionHandler)) return;
        ItemStack selectedArrowStack = SelectableArrow.getSelectedArrowStack(weaponStack, user);
        if (selectedArrowStack == null || selectionHandler.titanFabric$supportedArrows().contains(selectedArrowStack.getItem())) {
            return;
        }
        if (user instanceof ServerPlayer serverPlayer) {
            serverPlayer.displayClientMessage(Component.translatable("actionbar.titanfabric.not_compatible"), true);
        }

        List<ItemStack> selectableArrows = findAllSupportedArrowStacks(user, selectionHandler);
        ItemStack newSelectedStack = null;
        if (!selectableArrows.isEmpty()) newSelectedStack = selectableArrows.get(0);
        Optional<SelectableArrow.Index> index = SelectableArrow.Index.get(user, newSelectedStack);
        SelectableArrow.applySelectedArrowStack(weaponStack, index.orElse(null));
    }
}
