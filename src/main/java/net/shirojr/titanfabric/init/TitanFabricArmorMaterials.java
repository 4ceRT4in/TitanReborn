package net.shirojr.titanfabric.init;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.resources.ResourceKey;
import net.shirojr.titanfabric.TitanFabric;

import java.util.Map;

public interface TitanFabricArmorMaterials {
    CustomArmorMaterial CITRIN = new CustomArmorMaterial(
            register(
                    "citrin", 23,
                    Map.of(
                            ArmorType.HELMET, 2,
                            ArmorType.CHESTPLATE, 7,
                            ArmorType.LEGGINGS, 6,
                            ArmorType.BOOTS, 2
                    ),
                    SoundEvents.ARMOR_EQUIP_IRON,
                    9, 0.0f, 0.0f,
                    repairTag("citrin")
            ),
            23
    );

    CustomArmorMaterial EMBER = new CustomArmorMaterial(
            register(
                    "ember", 30,
                    Map.of(
                            ArmorType.HELMET, 3,
                            ArmorType.CHESTPLATE, 8,
                            ArmorType.LEGGINGS, 6,
                            ArmorType.BOOTS, 3
                    ),
                    SoundEvents.ARMOR_EQUIP_IRON,
                    10, 1.0f, 0.0f,
                    repairTag("ember")
            ),
            30
    );

    // humanoidArmor derives MAX_DAMAGE from this multiplier. A negative value
    // crashes ItemStack.getDamageValue; LegendArmorItem supplies UNBREAKABLE.
    CustomArmorMaterial LEGEND = new CustomArmorMaterial(
            register(
                    "legend", 1,
                    Map.of(
                            ArmorType.HELMET, 3,
                            ArmorType.CHESTPLATE, 8,
                            ArmorType.LEGGINGS, 6,
                            ArmorType.BOOTS, 3
                    ),
                    SoundEvents.ARMOR_EQUIP_DIAMOND,
                    25, 3.0f, 0.0f,
                    repairTag("legend")
            ),
            1
    );


    @SuppressWarnings("SameParameterValue")
    private static ArmorMaterial register(String name, int durabilityMultiplier, Map<ArmorType, Integer> defense,
                                          Holder<SoundEvent> equipSound,
                                          int enchantability, float toughness, float knockbackResistance,
                                          TagKey<Item> repairMaterial) {
        ResourceKey<EquipmentAsset> asset = ResourceKey.create(EquipmentAssets.ROOT_ID, TitanFabric.getId(name));
        return new ArmorMaterial(durabilityMultiplier, defense, enchantability, equipSound,
                toughness, knockbackResistance, repairMaterial, asset);
    }

    private static TagKey<Item> repairTag(String material) {
        return TagKey.create(Registries.ITEM, TitanFabric.getId("repair_materials/" + material));
    }

    record CustomArmorMaterial(ArmorMaterial material, int durabilityMultiplier) {
        public int getDurability(ArmorType type) {
            return type.getDurability(durabilityMultiplier());
        }
    }


    static void initialize() {
        // static initialisation
    }
}
