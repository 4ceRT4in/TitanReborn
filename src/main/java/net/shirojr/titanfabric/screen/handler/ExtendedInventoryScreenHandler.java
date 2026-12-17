package net.shirojr.titanfabric.screen.handler;

import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.shirojr.titanfabric.cca.component.ExtendedInventoryComponent;
import net.shirojr.titanfabric.init.TitanFabricScreenHandlers;
import net.shirojr.titanfabric.network.packet.ExtendedInventoryOpenPacket;

public class ExtendedInventoryScreenHandler extends AbstractContainerMenu {
    public static final Identifier BLOCK_ATLAS_TEXTURE = Identifier.withDefaultNamespace("textures/atlas/blocks.png");
    public static final Identifier EMPTY_HELMET_SLOT_TEXTURE = Identifier.withDefaultNamespace("item/empty_armor_slot_helmet");
    public static final Identifier EMPTY_CHESTPLATE_SLOT_TEXTURE = Identifier.withDefaultNamespace("item/empty_armor_slot_chestplate");
    public static final Identifier EMPTY_LEGGINGS_SLOT_TEXTURE = Identifier.withDefaultNamespace("item/empty_armor_slot_leggings");
    public static final Identifier EMPTY_BOOTS_SLOT_TEXTURE = Identifier.withDefaultNamespace("item/empty_armor_slot_boots");
    public static final Identifier EMPTY_OFFHAND_ARMOR_SLOT = Identifier.withDefaultNamespace("item/empty_armor_slot_shield");
    static final Identifier[] EMPTY_ARMOR_SLOT_TEXTURES = new Identifier[]{EMPTY_BOOTS_SLOT_TEXTURE, EMPTY_LEGGINGS_SLOT_TEXTURE, EMPTY_CHESTPLATE_SLOT_TEXTURE, EMPTY_HELMET_SLOT_TEXTURE};
    private static final EquipmentSlot[] EQUIPMENT_SLOT_ORDER = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private final Inventory baseInventory;
    private final ExtendedInventoryComponent data;

    public ExtendedInventoryScreenHandler(int syncId, Inventory playerInventory, ExtendedInventoryComponent inventoryComponent) {
        super(TitanFabricScreenHandlers.EXTENDED_INVENTORY, syncId);

        this.baseInventory = playerInventory;
        this.data = inventoryComponent;

        addInventorySlots(playerInventory);
        addHotbarSlots(playerInventory);
        addEquipmentSlots(playerInventory);
        addExtendedInventorySlots();
    }

    public ExtendedInventoryScreenHandler(int syncId, Inventory playerInventory, ExtendedInventoryOpenPacket packet) {
        this(syncId, playerInventory, packet.getExtendedInventory(playerInventory.player.level()));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack itemStack2 = slot.getItem();
            itemStack = itemStack2.copy();
            if (index < baseInventory.getContainerSize() - 1 ? !this.moveItemStackTo(itemStack2, baseInventory.getContainerSize() - 1, this.slots.size(), false) : !this.moveItemStackTo(itemStack2, 0, baseInventory.getContainerSize() - 1, false)) {
                return ItemStack.EMPTY;
            }
            if (itemStack2.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return itemStack;
    }

    @Override
    public void removed(Player player) {
        if (player instanceof ServerPlayer) {
            this.data.sync();
        }
        super.removed(player);
    }

    private void addInventorySlots(Inventory inventory) {
        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(inventory, j + (i + 1) * 9, 8 + j * 18, 84 + i * 18));
            }
        }
        this.addSlot(new Slot(inventory, 40, 77, 62) {
            @Override
            public void setByPlayer(ItemStack stack, ItemStack previousStack) {
                super.setByPlayer(stack, previousStack);
            }

            @Override
            public Pair<Identifier, Identifier> getNoItemIcon() {
                return Pair.of(InventoryMenu.BLOCK_ATLAS, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD);
            }
        });
    }

    private void addHotbarSlots(Inventory inventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(inventory, i, 8 + i * 18, 142));
        }
    }

    private void addEquipmentSlots(Inventory playerInventory) {
        for (int i = 0; i < 4; ++i) {
            final EquipmentSlot equipmentSlot = EQUIPMENT_SLOT_ORDER[i];
            this.addSlot(new Slot(playerInventory, 39 - i, 8, 8 + i * 18) {

                @Override
                public int getMaxStackSize() {
                    return 1;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return equipmentSlot == playerInventory.player.getEquipmentSlotForItem(stack);
                }

                @Override
                public boolean mayPickup(Player playerEntity) {
                    ItemStack itemStack = this.getItem();
                    if (!itemStack.isEmpty() && !playerEntity.isCreative() && EnchantmentHelper.has(itemStack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
                        return false;
                    }
                    return super.mayPickup(playerEntity);
                }

                @Override
                public Pair<Identifier, Identifier> getNoItemIcon() {
                    return Pair.of(BLOCK_ATLAS_TEXTURE, EMPTY_ARMOR_SLOT_TEXTURES[equipmentSlot.getIndex()]);
                }
            });
        }
    }

    private void addExtendedInventorySlots() {
        for (int row = 0; row < 2; row++) {
            for (int column = 0; column < 4; column++) {
                int index = column + row * 4;
                int x = column * 18;
                int y = row * 18;
                this.addSlot(new Slot(this.data.getInventory(), index, x + 90, y + 18));
            }
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

}
