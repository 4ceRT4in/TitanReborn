package net.shirojr.titanfabric.mixin;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.Properties.class)
public abstract class ItemPropertiesMixin {
    @Inject(method = "humanoidArmor", at = @At("RETURN"))
    private void titanfabric$doubleNetheriteArmorDurability(ArmorMaterial material, ArmorType type,
                                                             CallbackInfoReturnable<Item.Properties> cir) {
        if (material.assetId().equals(EquipmentAssets.NETHERITE)) {
            ((Item.Properties) (Object) this).durability(type.getDurability(material.durability() * 2));
        }
    }
}
