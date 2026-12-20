package net.shirojr.titanfabric.init;

import net.minecraft.world.level.block.*;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.block.custom.AdvancedAnvilBlock;
import net.shirojr.titanfabric.block.custom.DiamondFurnaceBlock;
import net.shirojr.titanfabric.block.custom.TitanFabricOreBlock;
import net.shirojr.titanfabric.block.custom.BarrelBombBlock;
import net.shirojr.titanfabric.entity.BarrelBombEntity;

@SuppressWarnings("unused")
public interface TitanFabricBlocks {
    Block LEGEND_CRYSTAL = registerBlock("legend_crystal",
            new AmethystClusterBlock(7, 3, BlockBehaviour.Properties.of().setId(blockKey("legend_crystal")).noOcclusion().randomTicks().sound(BlockSoundSets.AMETHYST_CLUSTER)
                    .strength(3.5F).lightLevel(state -> 10).requiresCorrectToolForDrops()));
    Block CITRIN_ORE = registerBlock("citrin_ore",
            new TitanFabricOreBlock(BlockBehaviour.Properties.of().setId(blockKey("citrin_ore")).sound(BlockSoundSets.STONE).mapColor(MapColor.COLOR_GRAY)
                    .destroyTime(4.5f).strength(3.0f, 3.0f).requiresCorrectToolForDrops(), 1, 3));
    Block EMBER_ORE = registerBlock("ember_ore",
            new TitanFabricOreBlock(BlockBehaviour.Properties.of().setId(blockKey("ember_ore")).sound(BlockSoundSets.NETHER_ORE).mapColor(MapColor.COLOR_RED)
                    .destroyTime(4.5f).strength(3.5f, 3.0f).requiresCorrectToolForDrops(), 1, 4));
    Block DEEPSLATE_LEGEND_ORE = registerBlock("deepslate_legend_ore",
            new TitanFabricOreBlock(BlockBehaviour.Properties.of().setId(blockKey("deepslate_legend_ore")).sound(BlockSoundSets.DEEPSLATE).mapColor(MapColor.DEEPSLATE)
                    .destroyTime(4.5f).strength(4.5f, 3.0f).requiresCorrectToolForDrops(), 1, 7));

    Block CITRIN_BLOCK = registerBlock("citrin_block",
            new Block(BlockBehaviour.Properties.of().setId(blockKey("citrin_block")).sound(BlockSoundSets.METAL).mapColor(MapColor.COLOR_YELLOW)
                    .destroyTime(12.0f).strength(6.0f).requiresCorrectToolForDrops()));
    Block EMBER_BLOCK = registerBlock("ember_block",
            new Block(BlockBehaviour.Properties.of().setId(blockKey("ember_block")).sound(BlockSoundSets.METAL).mapColor(MapColor.COLOR_RED)
                    .destroyTime(12.0f).strength(6.0f).requiresCorrectToolForDrops()));
    Block LEGEND_BLOCK = registerBlock("legend_block",
            new Block(BlockBehaviour.Properties.of().setId(blockKey("legend_block")).sound(BlockSoundSets.METAL).mapColor(MapColor.COLOR_PURPLE)
                    .destroyTime(12.0f).strength(6.0f).requiresCorrectToolForDrops()));

    Block DIAMOND_FURNACE = registerBlock("diamond_furnace",
            new DiamondFurnaceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.FURNACE).setId(blockKey("diamond_furnace")).mapColor(MapColor.COLOR_CYAN)
                    .requiresCorrectToolForDrops().strength(3.5f)));

    Block NETHERITE_ANVIL = registerBlock("netherite_anvil",
            new AdvancedAnvilBlock(BlockBehaviour.Properties.of().setId(blockKey("netherite_anvil")).mapColor(MapColor.COLOR_BLACK).noOcclusion()
                    .requiresCorrectToolForDrops().strength(5.0f, 1200.0f).sound(BlockSoundSets.ANVIL)));
    Block CITRIN_BARREL_BOMB = registerBlock("citrin_barrel_bomb",
            new BarrelBombBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TNT).setId(blockKey("citrin_barrel_bomb")), BarrelBombEntity.Type.CITRIN));
    Block EMBER_BARREL_BOMB = registerBlock("ember_barrel_bomb",
            new BarrelBombBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TNT).setId(blockKey("ember_barrel_bomb")), BarrelBombEntity.Type.EMBER));


    private static ResourceKey<Block> blockKey(String name) {
        return ResourceKey.create(Registries.BLOCK, TitanFabric.getId(name));
    }

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(BuiltInRegistries.BLOCK, TitanFabric.getId(name), block);
    }

    private static void registerBlockItem(String name, Block block) {
        Item.Properties settings = new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, TitanFabric.getId(name)))
                .useBlockDescriptionPrefix();
        if ("ember_block".equals(name) || "ember_barrel_bomb".equals(name)) {
            settings = settings.fireResistant();
        }
        Item registeredEntry = Registry.register(BuiltInRegistries.ITEM, TitanFabric.getId(name), new BlockItem(block, settings));
        TitanFabricItems.ALL_ITEMS.add(registeredEntry);
    }

    static void initialize() {
        // static initialisation
    }
}
