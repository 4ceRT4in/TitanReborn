package net.shirojr.titanfabric.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.TitanFabric;

import java.util.HashMap;
import java.util.List;

public interface TitanFabricDamageTypes {
    HashMap<ResourceKey<DamageType>, DamageTypePair> ALL_DAMAGE_TYPES = new HashMap<>();

    DamageTypePair FROSTBURN = register(new DamageType("frostburn", DamageScaling.NEVER, 0.0f),
            List.of(DamageTypeTags.BYPASSES_ARMOR, DamageTypeTags.BYPASSES_SHIELD, DamageTypeTags.BYPASSES_COOLDOWN,
                    DamageTypeTags.BYPASSES_RESISTANCE, DamageTypeTags.BYPASSES_EFFECTS, DamageTypeTags.BYPASSES_ENCHANTMENTS,
                    DamageTypeTags.IS_FREEZING, DamageTypeTags.BYPASSES_INVULNERABILITY, DamageTypeTags.NO_KNOCKBACK,
                    DamageTypeTags.NO_ANGER, DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES, DamageTypeTags.NO_IMPACT)
    );

    private static DamageTypePair register(DamageType type, List<TagKey<DamageType>> tags) {
        DamageTypePair damageTypePair = new DamageTypePair(type, tags);
        ALL_DAMAGE_TYPES.put(damageTypePair.get(), damageTypePair);
        return damageTypePair;
    }

    static DamageSource of(Level world, DamageTypePair type) {
        return new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type.get()));
    }

    static void bootstrap(BootstrapContext<DamageType> registerable) {
        for (var entry : ALL_DAMAGE_TYPES.entrySet()) {
            registerable.register(entry.getKey(), entry.getValue().instance);
        }
    }

    record DamageTypePair(DamageType instance, List<TagKey<DamageType>> tags) {
        public ResourceKey<DamageType> get() {
            return ResourceKey.create(Registries.DAMAGE_TYPE, TitanFabric.getId(instance.msgId()));
        }
    }

    static void initialize() {
        // static initialisation
    }
}
