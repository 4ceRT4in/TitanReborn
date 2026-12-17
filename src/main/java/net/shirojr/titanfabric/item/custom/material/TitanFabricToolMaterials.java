package net.shirojr.titanfabric.item.custom.material;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.TitanFabric;


public enum TitanFabricToolMaterials {

    WOOD(BlockTags.INCORRECT_FOR_WOODEN_TOOL, 59, 1.0f, 0.0f, 15,
            ItemTags.PLANKS),
    GOLD(BlockTags.INCORRECT_FOR_GOLD_TOOL, 32, 6.0f, 0.0f, 22,
            ItemTags.GOLD_TOOL_MATERIALS),
    STONE(BlockTags.INCORRECT_FOR_STONE_TOOL, 131, 2.0f, 0.0f, 5,
            ItemTags.STONE_TOOL_MATERIALS),
    IRON(BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 3.0f, 0.0f, 14,
            ItemTags.IRON_TOOL_MATERIALS),
    DIAMOND(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1561, 4.0f, 0.0f, 10,
            ItemTags.DIAMOND_TOOL_MATERIALS),
    NETHERITE(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2031, 5.0f, 0.0f, 15,
            ItemTags.NETHERITE_TOOL_MATERIALS),

    CITRIN(BlockTags.INCORRECT_FOR_IRON_TOOL, 500, 3.0f, 0.0f, 14,
            repairTag("citrin")),
    EMBER(BlockTags.INCORRECT_FOR_IRON_TOOL, 1000, 3.0f, 0.0f, 18,
            repairTag("ember")),
    LEGEND(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 0, 4.0f, 0.0f, 22,
            repairTag("legend")),

    CITRIN_GREAT(BlockTags.INCORRECT_FOR_IRON_TOOL, 1000, 3.0f, 0.0f, 10,
            repairTag("citrin")),
    EMBER_GREAT(BlockTags.INCORRECT_FOR_IRON_TOOL, 1500, 3.0f, 0.0f, 14,
            repairTag("ember")),
    DIAMOND_GREAT(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 2000, 4.0f, 0.0f, 10,
            ItemTags.DIAMOND_TOOL_MATERIALS),
    NETHERITE_GREAT(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2500, 5.0f, 0.0f, 15,
            ItemTags.NETHERITE_TOOL_MATERIALS),
    LEGEND_GREAT(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 0, 5.0f, 0.0f, 18,
            repairTag("legend"));

    private final TagKey<Block> inverseTag;
    private final int durability;
    private final float miningSpeedMultiplier;
    private final float attackDamage;
    private final int enchantability;
    private final TagKey<Item> repairItems;

    TitanFabricToolMaterials(TagKey<Block> inverseTag, int durability, float miningSpeedMultiplier, float attackDamage,
                             int enchantability, TagKey<Item> repairItems) {
        this.inverseTag = inverseTag;
        this.durability = durability;
        this.miningSpeedMultiplier = miningSpeedMultiplier;
        this.attackDamage = attackDamage;
        this.enchantability = enchantability;
        this.repairItems = repairItems;
    }

    public int getUses() {
        return this.durability;
    }

    public float getSpeed() {
        return this.miningSpeedMultiplier;
    }

    public float getAttackDamageBonus() {
        return this.attackDamage;
    }

    public TagKey<Block> getIncorrectBlocksForDrops() {
        return this.inverseTag;
    }

    public int getEnchantmentValue() {
        return this.enchantability;
    }

    public Ingredient getRepairIngredient() {
        return Ingredient.of(BuiltInRegistries.ITEM.getOrThrow(repairItems));
    }

    public ToolMaterial toToolMaterial() {
        return new ToolMaterial(inverseTag, durability, miningSpeedMultiplier, attackDamage, enchantability, repairItems);
    }

    private static TagKey<Item> repairTag(String material) {
        return TagKey.create(Registries.ITEM, TitanFabric.getId("repair_materials/" + material));
    }
}
