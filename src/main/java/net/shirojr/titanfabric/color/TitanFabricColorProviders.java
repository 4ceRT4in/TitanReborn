package net.shirojr.titanfabric.color;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.util.LoggerUtil;
import net.shirojr.titanfabric.util.effects.WeaponEffectData;
import net.shirojr.titanfabric.util.effects.WeaponEffectType;
import org.jetbrains.annotations.Nullable;

public class TitanFabricColorProviders {
    public static void register() {
        Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE,
                TitanFabric.getId("crossbow_projectile"), CrossbowProjectileTint.CODEC);
        LoggerUtil.devLogger("initialising color providers");
    }

    public record CrossbowProjectileTint(int layer) implements ItemTintSource {
        public static final MapCodec<CrossbowProjectileTint> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(Codec.INT.optionalFieldOf("layer", 0).forGetter(CrossbowProjectileTint::layer))
                        .apply(instance, CrossbowProjectileTint::new));

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity) {
            ChargedProjectiles loadedProjectiles = stack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
            if (loadedProjectiles.isEmpty()) return -1;

            ItemStack projectile = loadedProjectiles.items().getFirst().create();
            var effectData = WeaponEffectData.get(projectile, WeaponEffectType.INNATE_EFFECT);
            if (effectData.isPresent() && effectData.get().weaponEffect().getColor() != -1) {
                return effectData.get().weaponEffect().getColor();
            }
            if (layer == 0) {
                var potion = projectile.get(DataComponents.POTION_CONTENTS);
                if (potion != null) return potion.getColor();
            }
            return -1;
        }

        @Override
        public MapCodec<CrossbowProjectileTint> type() {
            return CODEC;
        }
    }
}
