package net.shirojr.titanfabric.mixin;

import net.minecraft.network.Connection;
import net.minecraft.network.TickablePacketListener;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.util.items.FireEnchantmentBanHelper;
import net.shirojr.titanfabric.item.custom.spear.TitanFabricSpearItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerPlayNetworkHandlerMixin
        extends ServerCommonPacketListenerImpl
        implements ServerGamePacketListener,
        ServerPlayerConnection,
        TickablePacketListener {

    @Shadow
    public ServerPlayer player;

    public ServerPlayNetworkHandlerMixin(MinecraftServer server, Connection connection, CommonListenerCookie clientData) {
        super(server, connection, clientData);
    }

    @Inject(method = "handleContainerClick", at = @At("HEAD"), cancellable = true)
    public void onClickSlot(ServerboundContainerClickPacket packet, CallbackInfo ci) {
        if (titanfabric$triesToRemoveLockedSpear(packet)) {
            markInventoryDirty(player);
            ci.cancel();
            return;
        }
        if (!FireEnchantmentBanHelper.isFireEnchantmentBanEnabled(player.level())) return;

        Slot clickedSlot = titanfabric$getClickedSlot(packet.slotNum());
        if (clickedSlot == null || clickedSlot.container != player.getInventory()) return;
        ItemStack stack = clickedSlot.getItem();
        if (stack.isEmpty()) return;

        if (FireEnchantmentBanHelper.stripFireEnchantments(stack)) {
            markInventoryDirty(player);
        }
    }

    @Inject(method = "handlePlayerAction", at = @At("HEAD"), cancellable = true)
    private void titanfabric$preventThrowingLockedSpear(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
        boolean dropAttempt = packet.getAction() == ServerboundPlayerActionPacket.Action.DROP_ITEM
                || packet.getAction() == ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS;
        if (!dropAttempt) return;

        boolean lockedMainHand = TitanFabricSpearItem.isThrowLocked(player, player.getMainHandItem());
        if (!lockedMainHand) return;
        markInventoryDirty(player);
        ci.cancel();
    }

    @Inject(method = "handleSetCreativeModeSlot", at = @At("HEAD"), cancellable = true)
    private void titanfabric$preventCreativeRemovalOfLockedSpear(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo ci) {
        int slot = packet.slotNum();
        boolean replacesLockedSlot = slot >= 1 && slot <= 45
                && TitanFabricSpearItem.isThrowLocked(player, player.inventoryMenu.getSlot(slot).getItem());
        boolean dropsLockedSpear = slot < 0 && TitanFabricSpearItem.isThrowLocked(player, packet.itemStack());
        if (!replacesLockedSlot && !dropsLockedSpear) return;
        markInventoryDirty(player);
        ci.cancel();
    }

    @Unique
    private boolean titanfabric$triesToRemoveLockedSpear(ServerboundContainerClickPacket packet) {
        Slot targetSlot = titanfabric$getClickedSlot(packet.slotNum());
        boolean targetIsPlayerInventory = targetSlot != null && targetSlot.container == player.getInventory();
        boolean lockedCursor = TitanFabricSpearItem.isThrowLocked(player, player.containerMenu.getCarried());
        boolean lockedTarget = targetSlot != null
                && TitanFabricSpearItem.isThrowLocked(player, targetSlot.getItem());
        boolean lockedTargetInPlayerInventory = lockedTarget && targetIsPlayerInventory;

        return switch (packet.containerInput()) {
            case PICKUP, QUICK_CRAFT -> lockedCursor && !targetIsPlayerInventory;
            case QUICK_MOVE -> lockedTargetInPlayerInventory
                    && player.containerMenu != player.inventoryMenu;
            case SWAP -> titanfabric$triesToSwapLockedSpear(packet, targetIsPlayerInventory);
            case THROW, CLONE -> lockedCursor || lockedTargetInPlayerInventory;
            case PICKUP_ALL -> false;
        };
    }

    @Unique
    private Slot titanfabric$getClickedSlot(int slot) {
        if (slot < 0 || slot >= player.containerMenu.slots.size()) return null;
        return player.containerMenu.getSlot(slot);
    }

    @Unique
    private boolean titanfabric$triesToSwapLockedSpear(ServerboundContainerClickPacket packet, boolean targetIsPlayerInventory) {
        int swapSlot = packet.buttonNum();
        ItemStack swappedStack = swapSlot >= 0 && swapSlot < 9
                ? player.getInventory().getItem(swapSlot)
                : swapSlot == 40 ? player.getOffhandItem() : ItemStack.EMPTY;
        boolean lockedSwappedStack = TitanFabricSpearItem.isThrowLocked(player, swappedStack);
        return lockedSwappedStack && !targetIsPlayerInventory;
    }

    @Unique
    private void markInventoryDirty(ServerPlayer player) {
        player.getInventory().setChanged();
        player.connection.send(new ClientboundContainerSetContentPacket(
                player.containerMenu.containerId,
                player.containerMenu.getStateId(),
                player.containerMenu.getItems(),
                player.containerMenu.getCarried()
        ));
    }
}
