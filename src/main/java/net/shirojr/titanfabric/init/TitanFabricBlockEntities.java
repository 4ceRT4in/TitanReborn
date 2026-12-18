package net.shirojr.titanfabric.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.block.entity.DiamondFurnaceBlockEntity;
import java.util.Set;

public interface TitanFabricBlockEntities {
    BlockEntityType<DiamondFurnaceBlockEntity> DIAMOND_FURNACE = register(
            "diamond_furnace",
            DiamondFurnaceBlockEntity::new,
            TitanFabricBlocks.DIAMOND_FURNACE
    );

    @SuppressWarnings("SameParameterValue")
    private static <T extends BlockEntity> BlockEntityType<T> register(String name,
                                                                       BlockEntityType.BlockEntitySupplier<? extends T> entityFactory,
                                                                       Block... blocks) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, TitanFabric.getId(name),
                new BlockEntityType<>(entityFactory, Set.of(blocks)));
    }

    static void initialize() {
        // static initialisation
    }
}
