package net.shirojr.titanfabric.cca.implementation;

import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.shirojr.titanfabric.cca.component.ExtendedInventoryComponent;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;

import java.util.Locale;
import java.util.function.Consumer;

public abstract class AbstractExtendedInventoryComponentImpl implements ExtendedInventoryComponent, AutoSyncedComponent {
    protected final SimpleContainer inventory;
    protected boolean dropInventory;

    public AbstractExtendedInventoryComponentImpl() {
        this.inventory = new SimpleContainer(getType().getSize());
        this.dropInventory = true;
    }

    @Override
    public SimpleContainer getInventory() {
        return inventory;
    }

    @Override
    public void modifyInventory(Consumer<SimpleContainer> consumer, boolean shouldSync) {
        consumer.accept(this.inventory);
        if (!shouldSync) return;
        this.sync();
    }

    @Override
    public boolean shouldDropInventory() {
        return this.dropInventory;
    }

    @Override
    public void setDropInventory(boolean shouldDropInventory, boolean shouldSync) {
        this.dropInventory = shouldDropInventory;
        if (!shouldSync) return;
        this.sync();
    }

    @SuppressWarnings("unused")
    public boolean hasAccess(@Nullable ServerPlayer player) {
        if (player == null) return false;
        return this.shouldSyncWith(player);
    }

    @Override
    public boolean shouldSyncWith(ServerPlayer player) {
        return Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS).test(player.createCommandSourceStack());
    }

    @Override
    public void readData(ValueInput input) {
        input.child("inventory" + StringUtils.upperCase(getType().name().toLowerCase(Locale.ROOT))).ifPresent(inventoryData -> {
            ContainerHelper.loadAllItems(inventoryData, inventory.getItems());
            setDropInventory(inventoryData.getBooleanOr("dropItemsOnDeath", shouldDropInventory()), true);
        });
    }

    @Override
    public void writeData(ValueOutput output) {
        ValueOutput inventoryData = output.child("inventory" + StringUtils.upperCase(getType().name().toLowerCase(Locale.ROOT)));
        ContainerHelper.saveAllItems(inventoryData, this.inventory.getItems());
        inventoryData.putBoolean("dropItemsOnDeath", shouldDropInventory());
    }
}
