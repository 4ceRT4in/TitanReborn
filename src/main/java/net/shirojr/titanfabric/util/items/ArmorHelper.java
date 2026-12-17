package net.shirojr.titanfabric.util.items;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.item.custom.armor.CitrinArmorItem;
import net.shirojr.titanfabric.item.custom.armor.EmberArmorItem;
import java.util.List;

public class ArmorHelper {
    public static List<ItemStack> getArmorStacks(LivingEntity entity) {
        return List.of(
                entity.getItemBySlot(EquipmentSlot.FEET),
                entity.getItemBySlot(EquipmentSlot.LEGS),
                entity.getItemBySlot(EquipmentSlot.CHEST),
                entity.getItemBySlot(EquipmentSlot.HEAD));
    }

    public static int getEmberArmorCount(LivingEntity entity) {
        int i = 0;
        for (ItemStack armorStack : getArmorStacks(entity)) {
            if (armorStack.getItem() instanceof EmberArmorItem) i++;
        }
        return i;
    }

    public static int getCitrinArmorCount(LivingEntity entity) {
        int i = 0;
        for (ItemStack armorStack : getArmorStacks(entity)) {
            if (armorStack.getItem() instanceof CitrinArmorItem) i++;
        }
        return i;
    }

    public static int getNetheriteArmorCount(LivingEntity entity) {
        int i = 0;
        for (ItemStack armorStack : getArmorStacks(entity)) {
            Equippable equippable = armorStack.get(DataComponents.EQUIPPABLE);
            if (equippable != null && equippable.assetId().filter(EquipmentAssets.NETHERITE::equals).isPresent()) {
                i++;
            }
        }
        return i;
    }
}
