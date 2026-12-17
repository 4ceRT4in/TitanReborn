package net.shirojr.titanfabric.init;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.shirojr.titanfabric.TitanFabric;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public interface TitanFabricArmorMaterials {
    CustomArmorMaterial CITRIN = new CustomArmorMaterial(
            register(
                    "citrin",
                    Map.of(
                            ArmorItem.Type.HELMET, 2,
                            ArmorItem.Type.CHESTPLATE, 7,
                            ArmorItem.Type.LEGGINGS, 6,
                            ArmorItem.Type.BOOTS, 2
                    ),
                    SoundEvents.ARMOR_EQUIP_IRON,
                    9, 0.0f, 0.0f,
                    () -> Ingredient.of(TitanFabricItems.CITRIN_SHARD)
            ),
            23
    );

    CustomArmorMaterial EMBER = new CustomArmorMaterial(
            register(
                    "ember",
                    Map.of(
                            ArmorItem.Type.HELMET, 3,
                            ArmorItem.Type.CHESTPLATE, 8,
                            ArmorItem.Type.LEGGINGS, 6,
                            ArmorItem.Type.BOOTS, 3
                    ),
                    SoundEvents.ARMOR_EQUIP_IRON,
                    10, 1.0f, 0.0f,
                    () -> Ingredient.of(TitanFabricItems.EMBER_INGOT)
            ),
            30
    );

    CustomArmorMaterial LEGEND = new CustomArmorMaterial(
            register(
                    "legend",
                    Map.of(
                            ArmorItem.Type.HELMET, 3,
                            ArmorItem.Type.CHESTPLATE, 8,
                            ArmorItem.Type.LEGGINGS, 6,
                            ArmorItem.Type.BOOTS, 3
                    ),
                    SoundEvents.ARMOR_EQUIP_DIAMOND,
                    25, 3.0f, 0.0f,
                    () -> Ingredient.of(TitanFabricItems.LEGEND_INGOT)
            ),
            -1
    );


    @SuppressWarnings("SameParameterValue")
    private static ArmorMaterial register(String name, Map<ArmorItem.Type, Integer> defense,
                                          Holder<SoundEvent> equipSound,
                                          int enchantability, float toughness, float knockbackResistance,
                                          Supplier<Ingredient> repairMaterial) {
        ArmorMaterial material = new ArmorMaterial(defense, enchantability, equipSound, repairMaterial,
                List.of(new ArmorMaterial.Layer(TitanFabric.getId(name))), toughness, knockbackResistance);
        return Registry.register(BuiltInRegistries.ARMOR_MATERIAL, TitanFabric.getId(name), material);
    }

    record CustomArmorMaterial(ArmorMaterial material, int durabilityMultiplier) {
        public Holder<ArmorMaterial> getRegistryEntry() {
            return BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(material());
        }

        public int getDurability(ArmorItem.Type type) {
            return type.getDurability(durabilityMultiplier());
        }
    }


    static void initialize() {
        // static initialisation
    }
}
