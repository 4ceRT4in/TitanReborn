package net.shirojr.titanfabric.screen.custom;

import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.SearchRecipeBookCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.screen.handler.DiamondFurnaceScreenHandler;

import java.util.List;

public class DiamondFurnaceScreen extends AbstractFurnaceScreen<DiamondFurnaceScreenHandler> {
    private static final Identifier LIT_PROGRESS_TEXTURE = Identifier.withDefaultNamespace("container/furnace/lit_progress");
    private static final Identifier BURN_PROGRESS_TEXTURE = Identifier.withDefaultNamespace("container/furnace/burn_progress");
    private static final Identifier TEXTURE = TitanFabric.getId("textures/gui/diamond_furnace.png");

    public DiamondFurnaceScreen(DiamondFurnaceScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title, Component.translatable("gui.recipebook.toggleRecipes.smeltable"),
                TEXTURE, LIT_PROGRESS_TEXTURE, BURN_PROGRESS_TEXTURE, List.of(
                        new RecipeBookComponent.TabInfo(SearchRecipeBookCategory.FURNACE),
                        new RecipeBookComponent.TabInfo(Items.PORKCHOP, RecipeBookCategories.FURNACE_FOOD),
                        new RecipeBookComponent.TabInfo(Items.STONE, RecipeBookCategories.FURNACE_BLOCKS),
                        new RecipeBookComponent.TabInfo(Items.LAVA_BUCKET, Items.EMERALD, RecipeBookCategories.FURNACE_MISC)
                ));
    }
}
