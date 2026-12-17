package net.shirojr.titanfabric.item.custom.material;

import com.google.common.base.Suppliers;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.shirojr.titanfabric.init.TitanFabricItems;

import java.util.function.Supplier;

public enum TitanFabricToolMaterials implements Tier {

    WOOD(BlockTags.INCORRECT_FOR_WOODEN_TOOL, 59, 1.0f, 0.0f, 15,
            Ingredient.of(ItemTags.PLANKS)),
    GOLD(BlockTags.INCORRECT_FOR_GOLD_TOOL, 32, 6.0f, 0.0f, 22,
            Ingredient.of(Items.GOLD_INGOT)),
    STONE(BlockTags.INCORRECT_FOR_STONE_TOOL, 131, 2.0f, 0.0f, 5,
            Ingredient.of(ItemTags.STONE_TOOL_MATERIALS)),
    IRON(BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 3.0f, 0.0f, 14,
            Ingredient.of(Items.IRON_INGOT)),
    DIAMOND(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1561, 4.0f, 0.0f, 10,
            Ingredient.of(Items.DIAMOND)),
    NETHERITE(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2031, 5.0f, 0.0f, 15,
            Ingredient.of(Items.NETHERITE_INGOT)),

    CITRIN(BlockTags.INCORRECT_FOR_IRON_TOOL, 500, 3.0f, 0.0f, 14,
            Ingredient.of(TitanFabricItems.CITRIN_SHARD)),
    EMBER(BlockTags.INCORRECT_FOR_IRON_TOOL, 1000, 3.0f, 0.0f, 18,
            Ingredient.of(TitanFabricItems.EMBER_INGOT)),
    LEGEND(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 0, 4.0f, 0.0f, 22,
            Ingredient.of(TitanFabricItems.LEGEND_INGOT)),

    CITRIN_GREAT(BlockTags.INCORRECT_FOR_IRON_TOOL, 1000, 3.0f, 0.0f, 10,
            Ingredient.of(TitanFabricItems.CITRIN_SHARD)),
    EMBER_GREAT(BlockTags.INCORRECT_FOR_IRON_TOOL, 1500, 3.0f, 0.0f, 14,
            Ingredient.of(TitanFabricItems.EMBER_INGOT)),
    DIAMOND_GREAT(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 2000, 4.0f, 0.0f, 10,
            Ingredient.of(Items.DIAMOND)),
    NETHERITE_GREAT(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2500, 5.0f, 0.0f, 15,
            Ingredient.of(Items.NETHERITE_INGOT)),
    LEGEND_GREAT(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 0, 5.0f, 0.0f, 18,
            Ingredient.of(TitanFabricItems.LEGEND_INGOT));

    private final TagKey<Block> inverseTag;
    private final int durability;
    private final float miningSpeedMultiplier;
    private final float attackDamage;
    private final int enchantability;
    private final Supplier<Ingredient> repairIngredientSupplier;

    TitanFabricToolMaterials(TagKey<Block> inverseTag, int durability, float miningSpeedMultiplier, float attackDamage,
                             int enchantability, Ingredient repairIngredient) {
        this.inverseTag = inverseTag;
        this.durability = durability;
        this.miningSpeedMultiplier = miningSpeedMultiplier;
        this.attackDamage = attackDamage;
        this.enchantability = enchantability;
        this.repairIngredientSupplier = Suppliers.memoize(() -> repairIngredient);
    }

    @Override
    public int getUses() {
        return this.durability;
    }

    @Override
    public float getSpeed() {
        return this.miningSpeedMultiplier;
    }

    @Override
    public float getAttackDamageBonus() {
        return this.attackDamage;
    }

    @Override
    public TagKey<Block> getIncorrectBlocksForDrops() {
        return this.inverseTag;
    }

    @Override
    public int getEnchantmentValue() {
        return this.enchantability;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return this.repairIngredientSupplier.get();
    }
}
