package net.shirojr.titanfabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.shirojr.titanfabric.init.TitanFabricDamageTypes;

import java.util.concurrent.CompletableFuture;

public class TitanFabricDynamicRegistriesDataGenerator extends FabricDynamicRegistryProvider {
    public TitanFabricDynamicRegistriesDataGenerator(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void configure(HolderLookup.Provider registries, Entries entries) {
        entries.addAll(registries.lookupOrThrow(Registries.CONFIGURED_FEATURE));
        entries.addAll(registries.lookupOrThrow(Registries.PLACED_FEATURE));
        for (var entry : TitanFabricDamageTypes.ALL_DAMAGE_TYPES.entrySet()) {
            entries.add(registries.lookupOrThrow(Registries.DAMAGE_TYPE), entry.getValue().get());
        }
    }

    @Override
    public String getName() {
        return "Titan Fabric Dynamic Registries Datagen";
    }
}
