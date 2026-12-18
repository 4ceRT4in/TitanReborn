package net.shirojr.titanfabric.cca.implementation;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.gamerules.GameRules;
import net.shirojr.titanfabric.TitanFabricComponents;

public class EntityExtendedInventoryImpl extends AbstractExtendedInventoryComponentImpl {
    private final LivingEntity provider;

    public EntityExtendedInventoryImpl(LivingEntity provider) {
        super();
        this.provider = provider;
    }

    @Override
    public Component getHeaderText() {
        return provider.getDisplayName();
    }

    @Override
    public InventoryType getType() {
        return InventoryType.ENTITY;
    }

    @Override
    public boolean shouldDropInventory() {
        return super.shouldDropInventory() && !(this.provider.level() instanceof ServerLevel serverLevel
                && serverLevel.getGameRules().get(GameRules.KEEP_INVENTORY));
    }

    @Override
    public void sync() {
        TitanFabricComponents.EXTENDED_INVENTORY_ENTITY.sync(this.provider);
    }

    @Override
    public boolean shouldSyncWith(ServerPlayer player) {
        return super.shouldSyncWith(player) || provider.equals(player);
    }
}
