package net.shirojr.titanfabric.event.custom;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.cca.component.ExtendedInventoryComponent;
import net.shirojr.titanfabric.effect.ImmunityEffect;

public class DeathEvents {
    public static void register() {
        ServerPlayerEvents.COPY_FROM.register(DeathEvents::handleRespawnData);
    }

    private static void handleRespawnData(ServerPlayer before, ServerPlayer after, boolean isAlive) {
        ImmunityEffect.resetImmunity(after);

        handleExtendedInventories(
                ExtendedInventoryComponent.getEntity(before),
                ExtendedInventoryComponent.getEntity(after)
        );
        if (before.getTeam() != null && after.getTeam() != null) {
            handleExtendedInventories(
                    ExtendedInventoryComponent.getTeam(before.getTeam()),
                    ExtendedInventoryComponent.getTeam(after.getTeam())
            );
        }
    }

    private static void handleExtendedInventories(ExtendedInventoryComponent oldInstance, ExtendedInventoryComponent newInstance) {
        if (oldInstance.shouldDropInventory() || oldInstance.equals(newInstance)) {
            return;
        }
        newInstance.modifyInventory(newInventory -> {
            newInventory.clearContent();
            Container oldInventory = oldInstance.getInventory();
            for (int i = 0; i < oldInventory.getContainerSize(); i++) {
                ItemStack stack = oldInventory.getItem(i);
                newInventory.setItem(i, stack);
            }
        }, true);
    }
}
