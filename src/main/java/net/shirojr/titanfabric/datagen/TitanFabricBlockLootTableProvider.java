package net.shirojr.titanfabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.shirojr.titanfabric.init.TitanFabricBlocks;
import net.shirojr.titanfabric.init.TitanFabricItems;

import java.util.concurrent.CompletableFuture;

public class TitanFabricBlockLootTableProvider extends FabricBlockLootSubProvider {
    private final CompletableFuture<HolderLookup.Provider> registryLookup;

    public TitanFabricBlockLootTableProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, registryLookup);
        this.registryLookup = registryLookup;
    }

    @Override
    public void generate() {
        dropSelf(TitanFabricBlocks.CITRIN_BLOCK);
        add(TitanFabricBlocks.CITRIN_ORE, addDropWithSilkAndFortune(TitanFabricBlocks.CITRIN_ORE, TitanFabricItems.CITRIN_SHARD, 1f, 1f));
        add(TitanFabricBlocks.DEEPSLATE_LEGEND_ORE, addDropWithSilkAndFortune(TitanFabricBlocks.DEEPSLATE_LEGEND_ORE, TitanFabricBlocks.LEGEND_CRYSTAL.asItem(), 1f, 1f));
        dropSelf(TitanFabricBlocks.DIAMOND_FURNACE);
        dropSelf(TitanFabricBlocks.EMBER_BLOCK);
        add(TitanFabricBlocks.EMBER_ORE, addDropWithSilkAndFortune(TitanFabricBlocks.EMBER_ORE, TitanFabricItems.EMBER_SHARD, 1f, 1f));
        dropSelf(TitanFabricBlocks.LEGEND_BLOCK);
        add(TitanFabricBlocks.LEGEND_CRYSTAL, addDropWithSilkAndFortune(TitanFabricBlocks.LEGEND_CRYSTAL, 1f, 1f));
        dropSelf(TitanFabricBlocks.NETHERITE_ANVIL);
    }

    public LootTable.Builder addDropWithSilkAndFortune(Block drop, Item item, float min, float max) {
        HolderLookup.RegistryLookup<Enchantment> impl = this.registryLookup.join().lookupOrThrow(Registries.ENCHANTMENT);
        return this.createSilkTouchDispatchTable(drop,
                this.applyExplosionDecay(drop, LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.between(Math.round(min), Math.round(max))))
                        .apply(ApplyBonusCount.addUniformBonusCount(impl.getOrThrow(Enchantments.FORTUNE)))
                )
        );
    }

    public LootTable.Builder addDropWithSilkAndFortune(Block drop, float min, float max) {
        return addDropWithSilkAndFortune(drop, drop.asItem(), min, max);
    }
}
