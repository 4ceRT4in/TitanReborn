package net.shirojr.titanfabric.item.custom.misc;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.shirojr.titanfabric.color.TitanFabricDyeProviders;
import net.shirojr.titanfabric.data.BackPackPreviewData;
import net.shirojr.titanfabric.data.BackPackContent;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.screen.handler.BackPackItemScreenHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BackPackItem extends Item {
    private final BackPackItem.Type backpackType;

    public BackPackItem(Properties settings, Type backPackType) {
        super(settings);
        this.backpackType = backPackType;
    }

    public BackPackItem.Type getBackpackType() {
        return this.backpackType;
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        if (hand.equals(InteractionHand.MAIN_HAND)) {
            openScreen(user, user.getItemInHand(hand));
        }
        return super.use(world, user, hand);
    }

    public static void openScreen(Player user, ItemStack backpackItemStack) {
        Level world = user.level();
        if (!(backpackItemStack.getItem() instanceof BackPackItem backPackItem))
            return;
        if (!world.isClientSide()) {
            user.openMenu(new ExtendedMenuProvider<>() {

                @Override
                public Object getScreenOpeningData(ServerPlayer player) {
                    return backpackItemStack;
                }

                @Override
                public Component getDisplayName() {
                    if(backPackItem.getBackpackType() == Type.POTION) return Component.translatable("item.titanfabric.potion_bundle_screen");
                    return Component.translatable(backpackItemStack.getItem().getDescriptionId());
                }

                @Override
                public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
                    Type backPackType = backPackItem.getBackpackType();
                    Container inventory = getInventoryFromComponents(backpackItemStack, backPackType);

                    return new BackPackItemScreenHandler(syncId, playerInventory, inventory, backPackType, backpackItemStack);
                }
            });
        }
    }

    public static Container getInventoryFromComponents(ItemStack itemStack, Type type) {
        BackPackContent content = itemStack.get(TitanFabricDataComponents.BACKPACK_CONTENT);

        Container inventory = new SimpleContainer(type.getSize());

        if (content == null) return inventory;
        for (int i = 0; i < Math.min(content.getItems().size(), type.getSize()); i++) {
            if(content.getItems().get(i).getItem() != TitanFabricItems.BACKPACK_BIG && content.getItems().get(i) != ItemStack.EMPTY && !content.getItems().get(i).getItem().equals(Blocks.AIR.asItem())) {
                inventory.setItem(i, content.getItems().get(i));
            }
        }

        return inventory;
    }

    public static void writeComponentsFromInventory(ItemStack itemStack, Container inventory) {
        List<ItemStack> items = new ArrayList<>();
        if(itemStack == null || itemStack.isEmpty() || itemStack.getItem() == Blocks.AIR.asItem()) return;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && stack != ItemStack.EMPTY && stack.getItem() != Blocks.AIR.asItem()) {
                items.add(stack);
            } else {
                items.add(new ItemStack(TitanFabricItems.BACKPACK_BIG)); // the codec doesnt allow empty itemstacks to be saved -> game crash, therefore just this placeholder item since it cannot be placed inside anyway lol
            }
        }
        BackPackContent content = new BackPackContent(items);
        itemStack.set(TitanFabricDataComponents.BACKPACK_CONTENT, content);
    }


    @Override
    public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
        return false;
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        TooltipDisplay display = stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        if (display.hideTooltip() || !display.shows(TitanFabricDataComponents.BACKPACK_CONTENT)) return Optional.empty();
        BackPackContent content = stack.get(TitanFabricDataComponents.BACKPACK_CONTENT);
        if (content == null || content.getItems().isEmpty()) return Optional.empty();
        List<ItemStack> previewStacks = new ArrayList<>();
        List<ItemStack> items = content.getItems();
        for (int i = items.size() - 1; i >= 0; i--) {
            ItemStack itemStack = items.get(i);
            if (itemStack.isEmpty() || itemStack.getItem() == TitanFabricItems.BACKPACK_BIG) continue;
            previewStacks.add(itemStack.copy());
        }
        if (previewStacks.isEmpty()) return Optional.empty();
        int occupiedSlots = previewStacks.size();
        int totalSlots = this.backpackType.getSize();
        return Optional.of(new BackPackPreviewData.ToolTipData(
                new BackPackPreviewData(previewStacks, occupiedSlots, totalSlots)
        ));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag type) {
        super.appendHoverText(stack, context, display, tooltip, type);
        TitanFabricDyeProviders.applyColorTooltip(tooltip, stack);
    }

    public enum Type {
        SMALL("small", 6, Rarity.UNCOMMON),
        MEDIUM("medium", 12, Rarity.RARE),
        BIG("big", 18, Rarity.EPIC),
        POTION("potion", 9, Rarity.RARE);

        private final String id;
        private final int size;
        private final Rarity rarity;

        Type(String id, int size, Rarity rarity) {
            this.id = id;
            this.size = size;
            this.rarity = rarity;
        }

        public String getId() {
            return id;
        }

        public int getSize() {
            return size;
        }

        @SuppressWarnings("unused")
        public Rarity getRarity() {
            return rarity;
        }
    }
}
