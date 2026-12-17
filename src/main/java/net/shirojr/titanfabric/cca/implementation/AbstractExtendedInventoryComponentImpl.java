package net.shirojr.titanfabric.cca.implementation;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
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
        return player.hasPermissions(2);
    }

    @Override
    public void readFromNbt(CompoundTag nbt, HolderLookup.Provider registryLookup) {
        CompoundTag inventoryNbt = nbt.getCompound("inventory" + StringUtils.upperCase(getType().name().toLowerCase(Locale.ROOT)));
        ContainerHelper.loadAllItems(inventoryNbt, inventory.getItems(), registryLookup);
        if (inventoryNbt.contains("dropItemsOnDeath")) {
            setDropInventory(inventoryNbt.getBoolean("dropItemsOnDeath"), true);
        }
    }

    @Override
    public void writeToNbt(CompoundTag nbt, HolderLookup.Provider registryLookup) {
        CompoundTag inventoryNbt = new CompoundTag();
        ContainerHelper.saveAllItems(inventoryNbt, this.inventory.getItems(), registryLookup);
        inventoryNbt.putBoolean("dropItemsOnDeath", shouldDropInventory());
        nbt.put("inventory" + StringUtils.upperCase(getType().name().toLowerCase(Locale.ROOT)), inventoryNbt);
    }
}
