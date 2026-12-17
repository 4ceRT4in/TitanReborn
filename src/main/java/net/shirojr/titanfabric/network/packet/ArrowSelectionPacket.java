package net.shirojr.titanfabric.network.packet;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.util.LoggerUtil;
import net.shirojr.titanfabric.util.items.ArrowSelectionHelper;
import net.shirojr.titanfabric.util.items.ProjectileStackSorter;
import net.shirojr.titanfabric.util.items.SelectableArrow;

import java.util.List;
import java.util.Optional;

public record ArrowSelectionPacket() implements CustomPacketPayload {
    public static final Type<ArrowSelectionPacket> IDENTIFIER =
            new Type<>(TitanFabric.getId("arrow_selection"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ArrowSelectionPacket> CODEC =
            StreamCodec.unit(new ArrowSelectionPacket());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return IDENTIFIER;
    }

    public void sendPacket() {
        ClientPlayNetworking.send(this);
    }

    public void handlePacket(ServerPlayNetworking.Context context) {
        ServerPlayer player = context.player();
        ItemStack weaponStack;
        if (player.getMainHandItem().getItem() instanceof SelectableArrow) {
            weaponStack = player.getMainHandItem();
        } else if (player.getOffhandItem().getItem() instanceof SelectableArrow) {
            weaponStack = player.getOffhandItem();
        } else {
            return;
        }
        if (!(weaponStack.getItem() instanceof SelectableArrow selectionHandler)) return;
        List<ItemStack> arrowStacks = ArrowSelectionHelper.findAllSupportedArrowStacks(player, selectionHandler);
        List<ItemStack> processedStacks = new ProjectileStackSorter(player, arrowStacks)
                .keepUniqueBestStacks()
                .sortItemType()
                .sortStackCount()
                .sortIsInBag()
                .getResult();

        if (processedStacks.isEmpty()) return;
        ItemStack newSelectedArrowStack;

        ItemStack selectedArrowStack = SelectableArrow.getSelectedArrowStack(weaponStack, player);
        if (selectedArrowStack == null) {
            newSelectedArrowStack = processedStacks.get(0);
        } else {
            if (processedStacks.contains(selectedArrowStack)) {
                int newIndexInArrowList = processedStacks.indexOf(selectedArrowStack) + 1;
                if (newIndexInArrowList > processedStacks.size() - 1) newIndexInArrowList = 0;
                newSelectedArrowStack = processedStacks.get(newIndexInArrowList);
            } else {
                newSelectedArrowStack = processedStacks.get(0);
            }
        }

        Component arrowStackName = newSelectedArrowStack.getItem().getName(newSelectedArrowStack);
        player.displayClientMessage(Component.translatable("actionbar.titanfabric.arrow_selection").append(arrowStackName), true);

        Optional<SelectableArrow.Index> newStackIndex = SelectableArrow.Index.get(player, newSelectedArrowStack);

        boolean changedComponent = false;
        if (newStackIndex.isPresent()) {
            changedComponent = SelectableArrow.applySelectedArrowStack(weaponStack, newStackIndex.orElse(null));
        }

        LoggerUtil.devLogger("SelectedStack: %s | Changed final Stack Component: %s".formatted(newSelectedArrowStack.getHoverName(), changedComponent));
    }
}
