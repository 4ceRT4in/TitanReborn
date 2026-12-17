package net.shirojr.titanfabric.network.packet;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.cca.component.ExtendedInventoryComponent;
import net.shirojr.titanfabric.screen.handler.ExtendedInventoryScreenHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * @param playerEntityId Player, who will view the screen for the Extended Inventory
 * @param targetEntityId Entity, which Extended Inventory content will be displayed.
 *                       This prefers the Team Inventory over the private Inventory.
 *                       If {@link Optional#empty()}, this will open the Global Extended Inventory instead.
 */
public record ExtendedInventoryOpenPacket(int playerEntityId,
                                          Optional<Integer> targetEntityId) implements CustomPacketPayload {
    public static final Type<ExtendedInventoryOpenPacket> IDENTIFIER =
            new Type<>(TitanFabric.getId("extended_inventory_open"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ExtendedInventoryOpenPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ExtendedInventoryOpenPacket::playerEntityId,
            ByteBufCodecs.optional(ByteBufCodecs.VAR_INT), ExtendedInventoryOpenPacket::targetEntityId,
            ExtendedInventoryOpenPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return IDENTIFIER;
    }

    public void sendPacket() {
        ClientPlayNetworking.send(this);
    }

    @Nullable
    public ExtendedInventoryComponent getExtendedInventory(Level world) {
        if (this.targetEntityId.isEmpty()) {
            return ExtendedInventoryComponent.getGlobal(world);
        }
        if (!(world.getEntity(this.targetEntityId.get()) instanceof LivingEntity livingEntity)) return null;
        return ExtendedInventoryComponent.getTeamOrEntity(livingEntity);
    }

    public void handlePacket(ServerPlayNetworking.Context context) {
        ServerLevel world = context.player().serverLevel();
        if (!(world.getEntity(this.playerEntityId) instanceof ServerPlayer player)) return;
        ExtendedInventoryComponent extendedInventory = ExtendedInventoryOpenPacket.this.getExtendedInventory(player.serverLevel());

        player.openMenu(new ExtendedScreenHandlerFactory<ExtendedInventoryOpenPacket>() {
            @Override
            public ExtendedInventoryOpenPacket getScreenOpeningData(ServerPlayer player) {
                return new ExtendedInventoryOpenPacket(
                        ExtendedInventoryOpenPacket.this.playerEntityId,
                        ExtendedInventoryOpenPacket.this.targetEntityId
                );
            }

            @Override
            public Component getDisplayName() {
                if (extendedInventory == null) return Component.empty();
                return extendedInventory.getHeaderText();
            }

            @Override
            public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
                ExtendedInventoryComponent extendedInventory = ExtendedInventoryOpenPacket.this.getExtendedInventory(world);
                return new ExtendedInventoryScreenHandler(syncId, playerInventory, extendedInventory);
            }
        });
    }
}
