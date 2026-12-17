package net.shirojr.titanfabric.init;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.data.BackPackContent;
import net.shirojr.titanfabric.data.PotionBundleContent;
import net.shirojr.titanfabric.util.TitanFabricCodecs;
import net.shirojr.titanfabric.util.effects.ArmorPlateType;
import net.shirojr.titanfabric.util.effects.WeaponEffect;
import net.shirojr.titanfabric.util.effects.WeaponEffectData;

import java.util.HashSet;
import java.util.function.Consumer;

public interface TitanFabricDataComponents {
    DataComponentType<Boolean> ACTIVATED = register("activated",
            builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    DataComponentType<Integer> MULTI_BOW_MAX_ARROWS_COUNT = register("max_arrow_count",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    DataComponentType<Integer> MULTI_BOW_ARROWS_COUNT = register("arrow_count",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    DataComponentType<Integer> MULTI_BOW_PROJECTILE_TICK = register("shooting_tick",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    DataComponentType<WeaponEffect> WEAPON_EFFECT = register("weapon_effect",
            builder -> builder.persistent(WeaponEffect.CODEC).networkSynchronized(WeaponEffect.PACKET_CODEC));

    DataComponentType<HashSet<WeaponEffectData>> WEAPON_EFFECTS = register("weapon_effects",
            weaponEffectDataBuilder -> weaponEffectDataBuilder
                    .persistent(TitanFabricCodecs.WEAPON_EFFECTS)
                    .networkSynchronized(WeaponEffectData.PACKET_CODEC.apply(ByteBufCodecs.collection(HashSet::new)))
    );

    DataComponentType<BackPackContent> BACKPACK_CONTENT = register("backpack_content",
            builder -> builder.persistent(BackPackContent.CODEC).networkSynchronized(BackPackContent.PACKET_CODEC));

    DataComponentType<PotionBundleContent> POTION_BUNDLE_CONTENT = register("potion_bundle_content",
            builder -> builder.persistent(PotionBundleContent.CODEC).networkSynchronized(PotionBundleContent.PACKET_CODEC));

    DataComponentType<Integer> SELECTED_PROJECTILE = register("selected_projectile_index",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    DataComponentType<Integer> CONTAINER_FOR_SELECTED_PROJECTILE = register("container_index",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));


    DataComponentType<ArmorPlateType> ARMOR_PLATING = register("armor_plating",
            builder -> builder.persistent(ArmorPlateType.CODEC).networkSynchronized(ArmorPlateType.PACKET_CODEC));

    @SuppressWarnings("SameParameterValue")
    private static <T> DataComponentType<T> register(String name, Consumer<DataComponentType.Builder<T>> componentTypeConsumer) {
        DataComponentType.Builder<T> builder = DataComponentType.builder();
        componentTypeConsumer.accept(builder);
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, TitanFabric.getId(name), builder.build());
    }

    static void initialize() {
        // static initialisation
    }
}
