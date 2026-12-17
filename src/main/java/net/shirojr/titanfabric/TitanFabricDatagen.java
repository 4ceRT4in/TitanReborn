package net.shirojr.titanfabric;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.shirojr.titanfabric.datagen.*;
import net.shirojr.titanfabric.init.TitanFabricDamageTypes;
import net.shirojr.titanfabric.world.feature.TitanFabricConfiguredFeatures;
import net.shirojr.titanfabric.world.feature.TitanFabricPlacedFeatures;

public class TitanFabricDatagen implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

        pack.addProvider(TitanFabricModelProvider::new);
        pack.addProvider(TitanFabricRecipeProvider::new);
        pack.addProvider(TitanFabricBlockLootTableProvider::new);
        pack.addProvider(TitanFabricDynamicRegistriesDataGenerator::new);
        TitanFabricTagProviders.addProviders(pack);
    }

    @Override
    public void buildRegistry(RegistrySetBuilder registryBuilder) {
        DataGeneratorEntrypoint.super.buildRegistry(registryBuilder);

        registryBuilder.add(Registries.CONFIGURED_FEATURE, TitanFabricConfiguredFeatures::bootstrap);
        registryBuilder.add(Registries.PLACED_FEATURE, TitanFabricPlacedFeatures::bootstrap);
        registryBuilder.add(Registries.DAMAGE_TYPE, TitanFabricDamageTypes::bootstrap);
    }
}
