package net.shirojr.titanfabric.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.entity.CitrinStarEntity;
import net.shirojr.titanfabric.entity.TitanFabricArrowEntity;
import net.shirojr.titanfabric.entity.SpearEntity;
import net.shirojr.titanfabric.entity.BarrelBombEntity;
import net.shirojr.titanfabric.util.LoggerUtil;

public class TitanFabricEntities {
    public static final EntityType<TitanFabricArrowEntity> ARROW_ITEM = register("arrow",
            EntityType.Builder.<TitanFabricArrowEntity>of(TitanFabricArrowEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
    );

    public static final EntityType<CitrinStarEntity> CITRIN_STAR = register("citrin_star",
            EntityType.Builder.<CitrinStarEntity>of(CitrinStarEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
    );

    public static final EntityType<SpearEntity> SPEAR = register("spear",
            EntityType.Builder.<SpearEntity>of(SpearEntity::new, MobCategory.MISC).sized(0.5f, 0.5f));
    public static final EntityType<BarrelBombEntity> BARREL_BOMB = register("barrel_bomb",
            EntityType.Builder.<BarrelBombEntity>of(BarrelBombEntity::new, MobCategory.MISC).sized(0.98f, 0.98f));

    private static <E extends Entity> EntityType<E> register(String name, EntityType.Builder<E> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, TitanFabric.getId(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, TitanFabric.getId(name), builder.build(key));
    }


    public static void register() {
        LoggerUtil.devLogger("Initialize Entities");
    }
}
