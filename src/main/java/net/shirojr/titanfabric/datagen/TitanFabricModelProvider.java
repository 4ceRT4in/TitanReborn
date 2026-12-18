package net.shirojr.titanfabric.datagen;


import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.init.TitanFabricBlocks;
import net.shirojr.titanfabric.init.TitanFabricItems;
import java.util.Map;

import static net.minecraft.client.data.models.BlockModelGenerators.plainVariant;
import static net.minecraft.client.data.models.BlockModelGenerators.ROTATION_HORIZONTAL_FACING_ALT;

public class TitanFabricModelProvider extends FabricModelProvider {
    public TitanFabricModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators generator) {
        generator.createTrivialCube(TitanFabricBlocks.CITRIN_BLOCK);
        generator.createTrivialCube(TitanFabricBlocks.CITRIN_ORE);

        generator.createTrivialCube(TitanFabricBlocks.EMBER_BLOCK);
        generator.createTrivialCube(TitanFabricBlocks.EMBER_ORE);

        generator.createTrivialCube(TitanFabricBlocks.DEEPSLATE_LEGEND_ORE);
        generator.createTrivialCube(TitanFabricBlocks.LEGEND_BLOCK);

        generator.createCrystalCluster(TitanFabricBlocks.LEGEND_CRYSTAL);
        // registerAmethystWithItem(generator, TitanFabricBlocks.LEGEND_CRYSTAL);

        generator.blockStateOutput.accept(BlockModelGenerators
                .createSimpleBlock(TitanFabricBlocks.NETHERITE_ANVIL, plainVariant(TitanFabric.getId("block/netherite_anvil")))
                .with(ROTATION_HORIZONTAL_FACING_ALT)
        );

        generator.createFurnace(TitanFabricBlocks.DIAMOND_FURNACE, TexturedModel.ORIENTABLE_ONLY_TOP);
    }

    @Override
    public void generateItemModels(ItemModelGenerators generator) {
        generator.generateFlatItem(TitanFabricBlocks.LEGEND_CRYSTAL.asItem(), ModelTemplates.FLAT_ITEM);
        generator.generateTrimmableArmorSet(TitanFabricItems.LEGEND_HELMET, TitanFabricItems.LEGEND_CHESTPLATE,
                TitanFabricItems.LEGEND_LEGGINGS, TitanFabricItems.LEGEND_BOOTS, false, Map.of());
        generator.generateTrimmableArmorSet(TitanFabricItems.CITRIN_HELMET, TitanFabricItems.CITRIN_CHESTPLATE,
                TitanFabricItems.CITRIN_LEGGINGS, TitanFabricItems.CITRIN_BOOTS, false, Map.of());
        generator.generateTrimmableArmorSet(TitanFabricItems.EMBER_HELMET, TitanFabricItems.EMBER_CHESTPLATE,
                TitanFabricItems.EMBER_LEGGINGS, TitanFabricItems.EMBER_BOOTS, false, Map.of());
    }
}
