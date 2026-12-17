package net.shirojr.titanfabric.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.shirojr.titanfabric.init.TitanFabricBlockEntities;
import net.shirojr.titanfabric.screen.handler.DiamondFurnaceScreenHandler;

public class DiamondFurnaceBlockEntity extends AbstractFurnaceBlockEntity {

    public DiamondFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(TitanFabricBlockEntities.DIAMOND_FURNACE, pos, state, RecipeType.SMELTING);
        this.items = NonNullList.withSize(4, ItemStack.EMPTY);
    }
    @Override
    public int getContainerSize() {
        return 4;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.titanfabric.diamond_furnace");
    }

    @Override
    protected AbstractContainerMenu createMenu(int syncId, Inventory playerInventory) {
        return new DiamondFurnaceScreenHandler(syncId, playerInventory, this, this.dataAccess);
    }
}
