package net.shirojr.titanfabric.screen.handler;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.LingeringPotionItem;
import net.minecraft.world.item.SplashPotionItem;
import net.shirojr.titanfabric.init.TitanFabricScreenHandlers;
import net.shirojr.titanfabric.item.custom.misc.BackPackItem;

import java.awt.*;

public class BackPackItemScreenHandler extends AbstractContainerMenu {
    private final Container inventory;
    private final BackPackItem.Type backPackType;
    private final ItemStack backpackStack;

    public BackPackItemScreenHandler(int syncId, Inventory playerInventory, BackPackItem.Type type, ItemStack backpackStack) {
        this(syncId, playerInventory, new SimpleContainer(type.getSize()), type, backpackStack);
    }

    public BackPackItemScreenHandler(int syncId, Inventory playerInventory, Container inventory, BackPackItem.Type backPackType, ItemStack backpackStack) {
        super(backPackType == BackPackItem.Type.SMALL ? TitanFabricScreenHandlers.BACKPACK_ITEM_SMALL_SCREEN_HANDLER
                        : backPackType == BackPackItem.Type.MEDIUM ? TitanFabricScreenHandlers.BACKPACK_ITEM_MEDIUM_SCREEN_HANDLER
                        : backPackType == BackPackItem.Type.BIG ? TitanFabricScreenHandlers.BACKPACK_ITEM_BIG_SCREEN_HANDLER
                        : TitanFabricScreenHandlers.POTION_BUNDLE_SCREEN_HANDLER,
                syncId);
        checkContainerSize(inventory, backPackType.getSize());

        this.inventory = inventory;
        this.backPackType = backPackType;
        this.backpackStack = backpackStack;

        inventory.startOpen(playerInventory.player);

        Point location;
        switch (backPackType) {
            case MEDIUM -> location = new Point(35, 22);
            case BIG -> location = new Point(35, 18);
            case POTION -> location = new Point(62, 17);
            default -> location = new Point(35, 34);
        }
        addStorageSlots(backPackType, location);
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
    }

    public BackPackItem.Type getBackPackItemType() {
        return this.backPackType;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.backpackStack.getItem() instanceof BackPackItem;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if(player == null || player.isDeadOrDying() || backpackStack == null || inventory == null) return;
        BackPackItem.writeComponentsFromInventory(backpackStack, inventory);
    }

    private void addStorageSlots(BackPackItem.Type type, Point pos) {
        int columns;
        int rows;
        if (type == BackPackItem.Type.POTION) {
            columns = 3;
            rows = 3;
        } else {
            columns = 6;
            rows = type.getSize() / columns;
        }

        int slotSize = 18;
        Point slotPos = new Point(pos);

        int slotIndex = 0;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                slotPos.y = pos.y + (slotSize * row);
                slotPos.x = pos.x + (slotSize * column);

                this.addSlot(new Slot(this.inventory, slotIndex, slotPos.x, slotPos.y, Slot.Section.CONTAINER) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        if (stack.getItem() instanceof BackPackItem) {
                            return false;
                        }
                        return super.mayPlace(stack);
                    }
                });
                slotIndex++;
            }
            slotPos.x = pos.x;
        }
    }

    @Override
    public void clicked(int slotId, int button, ContainerInput actionType, Player player) {
        if(player.getMainHandItem().isEmpty()) {
            super.clicked(slotId, button, actionType, player);
            return;
        }
        if (this.backPackType == BackPackItem.Type.POTION && slotId >= 0 && slotId < this.inventory.getContainerSize()) {
            ItemStack itemToCheck;
            if (actionType == ContainerInput.SWAP) {
                itemToCheck = player.getInventory().getItem(button);
            } else {
                itemToCheck = this.getCarried();
            }
            if (!itemToCheck.isEmpty() && !(itemToCheck.getItem() instanceof SplashPotionItem || itemToCheck.getItem() instanceof LingeringPotionItem)) {
                return;
            }
        }
        if(slotId >= 0){
            Slot slot = this.slots.get(slotId);
            if (actionType == ContainerInput.SWAP && button >= 0 && button < 9) {
                ItemStack swappedItem = player.getInventory().getItem(button);
                if (swappedItem == player.getMainHandItem()) {
                    return;
                }
            }
            if (slot.hasItem()) {
                ItemStack stackInSlot = slot.getItem();
                if (stackInSlot == player.getMainHandItem() || this.getCarried() == player.getMainHandItem()) {
                    if (actionType == ContainerInput.THROW || actionType == ContainerInput.SWAP || actionType == ContainerInput.QUICK_MOVE ||
                            actionType == ContainerInput.PICKUP || actionType == ContainerInput.CLONE ||
                            actionType == ContainerInput.QUICK_CRAFT || actionType == ContainerInput.PICKUP_ALL) {
                        return;
                    }
                }
            }
        }
        if (this.getCarried() != player.getMainHandItem()) {
            super.clicked(slotId, button, actionType, player);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack itemStack2 = slot.getItem();
            itemStack = itemStack2.copy();
            if (this.backPackType == BackPackItem.Type.POTION) {
                if (index >= this.inventory.getContainerSize() && !(itemStack2.getItem() instanceof SplashPotionItem || itemStack2.getItem() instanceof LingeringPotionItem)) {
                    return ItemStack.EMPTY;
                }
            }
            if (index < this.inventory.getContainerSize()) {
                if (!this.moveItemStackTo(itemStack2, this.inventory.getContainerSize(), this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!this.moveItemStackTo(itemStack2, 0, this.inventory.getContainerSize(), false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (itemStack2.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return itemStack;
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18, Slot.Section.INVENTORY));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; i++) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142, Slot.Section.HOTBAR));
        }
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        if (stack == this.backpackStack)
            return false;
        return super.canTakeItemForPickAll(stack, slot);
    }
}
