package net.shirojr.titanfabric.cca.implementation;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.shirojr.titanfabric.TitanFabricComponents;
import org.jetbrains.annotations.Nullable;

public class TeamExtendedInventoryImpl extends AbstractExtendedInventoryComponentImpl {
    private final PlayerTeam provider;
    @SuppressWarnings({"FieldCanBeLocal", "unused"})
    private final Scoreboard scoreboard;
    @SuppressWarnings({"FieldCanBeLocal", "unused"})
    @Nullable
    private final MinecraftServer server;

    public TeamExtendedInventoryImpl(PlayerTeam provider, Scoreboard scoreboard, @Nullable MinecraftServer server) {
        super();
        this.provider = provider;
        this.scoreboard = scoreboard;
        this.server = server;
    }

    @Override
    public Component getHeaderText() {
        return provider.getDisplayName();
    }

    @Override
    public InventoryType getType() {
        return InventoryType.TEAM;
    }

    @Override
    public boolean shouldDropInventory() {
        if (!super.shouldDropInventory()) return false;
        if (server == null) return false;
        return !server.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY);
    }

    @Override
    public void sync() {
        TitanFabricComponents.EXTENDED_INVENTORY_TEAM.sync(this.provider);
    }

    @Override
    public boolean shouldSyncWith(ServerPlayer player) {
        if (super.shouldSyncWith(player)) return true;
        if (player.getTeam() == null) return false;
        return player.getTeam().equals(this.provider);
    }
}
