package net.shirojr.titanfabric.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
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
                    .build()
    );

    public static final EntityType<CitrinStarEntity> CITRIN_STAR = register("citrin_star",
            EntityType.Builder.<CitrinStarEntity>of(CitrinStarEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
                    .build()
    );

    public static final EntityType<SpearEntity> SPEAR = register("spear",
            EntityType.Builder.<SpearEntity>of(SpearEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).build());
    public static final EntityType<BarrelBombEntity> BARREL_BOMB = register("barrel_bomb",
            EntityType.Builder.<BarrelBombEntity>of(BarrelBombEntity::new, MobCategory.MISC).sized(0.98f, 0.98f).build());

    private static <E extends Entity, T extends EntityType<E>> T register(String name, T entityType) {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, TitanFabric.getId(name), entityType);
    }


    public static void register() {
        LoggerUtil.devLogger("Initialize Entities");
    }
}
