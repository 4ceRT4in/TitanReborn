package net.shirojr.titanfabric.cca.implementation;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.Scoreboard;
import net.shirojr.titanfabric.TitanFabricComponents;
import org.jetbrains.annotations.Nullable;

public class GlobalExtendedInventoryImpl extends AbstractExtendedInventoryComponentImpl {
    private final Scoreboard provider;
    @SuppressWarnings({"FieldCanBeLocal", "unused"})
    @Nullable
    private final MinecraftServer server;

    public GlobalExtendedInventoryImpl(Scoreboard scoreboard, @Nullable MinecraftServer server) {
        super();
        this.provider = scoreboard;
        this.server = server;
        this.dropInventory = false;
    }

    @Override
    public Component getHeaderText() {
        return Component.literal("Global Inventory");
    }

    @Override
    public InventoryType getType() {
        return InventoryType.GLOBAL;
    }

    @Override
    public boolean shouldDropInventory() {
        return false;
    }

    @Override
    public void setDropInventory(boolean shouldDropInventory, boolean shouldSync) {
        if (shouldDropInventory) {
            throw new UnsupportedOperationException("Global Extended Inventories can't be dropped");
        }
    }

    @Override
    public void sync() {
        TitanFabricComponents.EXTENDED_INVENTORY_GLOBAL.sync(this.provider);
    }

    @Override
    public boolean shouldSyncWith(ServerPlayer player) {
        return super.shouldSyncWith(player);
    }
}
