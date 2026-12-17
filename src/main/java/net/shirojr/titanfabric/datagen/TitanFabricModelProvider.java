package net.shirojr.titanfabric.datagen;


import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.data.models.model.TexturedModel;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.init.TitanFabricBlocks;
import net.shirojr.titanfabric.init.TitanFabricItems;

import static net.minecraft.data.models.BlockModelGenerators.createHorizontalFacingDispatchAlt;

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

        generator.createAmethystCluster(TitanFabricBlocks.LEGEND_CRYSTAL);
        // registerAmethystWithItem(generator, TitanFabricBlocks.LEGEND_CRYSTAL);

        generator.blockStateOutput.accept(BlockModelGenerators
                .createSimpleBlock(TitanFabricBlocks.NETHERITE_ANVIL, TitanFabric.getId("block/netherite_anvil"))
                .with(createHorizontalFacingDispatchAlt())
        );

        generator.createFurnace(TitanFabricBlocks.DIAMOND_FURNACE, TexturedModel.ORIENTABLE_ONLY_TOP);
    }

    @Override
    public void generateItemModels(ItemModelGenerators generator) {
        generator.generateFlatItem(TitanFabricBlocks.LEGEND_CRYSTAL.asItem(), ModelTemplates.FLAT_ITEM);
        generator.generateArmorTrims(TitanFabricItems.LEGEND_HELMET);
        generator.generateArmorTrims(TitanFabricItems.LEGEND_CHESTPLATE);
        generator.generateArmorTrims(TitanFabricItems.LEGEND_LEGGINGS);
        generator.generateArmorTrims(TitanFabricItems.LEGEND_BOOTS);

        generator.generateArmorTrims(TitanFabricItems.CITRIN_HELMET);
        generator.generateArmorTrims(TitanFabricItems.CITRIN_CHESTPLATE);
        generator.generateArmorTrims(TitanFabricItems.CITRIN_LEGGINGS);
        generator.generateArmorTrims(TitanFabricItems.CITRIN_BOOTS);

        generator.generateArmorTrims(TitanFabricItems.EMBER_HELMET);
        generator.generateArmorTrims(TitanFabricItems.EMBER_CHESTPLATE);
        generator.generateArmorTrims(TitanFabricItems.EMBER_LEGGINGS);
        generator.generateArmorTrims(TitanFabricItems.EMBER_BOOTS);
    }
}
