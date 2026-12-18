package net.shirojr.titanfabric.cca.implementation;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.shirojr.titanfabric.TitanFabricComponents;
import net.shirojr.titanfabric.cca.component.FrostburnComponent;
import net.shirojr.titanfabric.init.TitanFabricDamageTypes;
import net.shirojr.titanfabric.init.TitanFabricStatusEffects;
import net.shirojr.titanfabric.item.custom.armor.LegendArmorItem;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;

public class FrostburnComponentImpl implements FrostburnComponent, AutoSyncedComponent {

    private final LivingEntity provider;

    private float frostburn;
    private float frostburnLimit;
    private long tick;
    private int frostburnTickSpeedIncrease = 20;
    private int frostburnTickSpeedDecrease = 1;
    private Phase currentPhase = Phase.INCREASE;

    public FrostburnComponentImpl(LivingEntity provider) {
        this.provider = provider;
    }

    @Override
    public LivingEntity getProvider() {
        return provider;
    }

    @Override
    public float getMissingHealth() {
        return Math.max(0, getLimitedMaxHealth() - provider.getHealth());
    }

    /**
     * Entity should not die because of Frostburn alone. This is the original max health with a safety gap
     */
    @Override
    public float getMaxAllowedFrostburn() {
        return provider.getMaxHealth() - SAFETY_THRESHOLD;
    }

    @Override
    public int getFrostburnTickSpeedIncrease() {
        return frostburnTickSpeedIncrease;
    }

    @Override
    public void setFrostburnTickSpeedIncrease(int speed) {
        this.frostburnTickSpeedIncrease = Math.max(0, speed);
    }

    @Override
    public int getFrostburnTickSpeedDecrease() {
        return frostburnTickSpeedDecrease;
    }

    @Override
    public void setFrostburnTickSpeedDecrease(int frostburnTickSpeedDecrease) {
        this.frostburnTickSpeedDecrease = frostburnTickSpeedDecrease;
    }

    @Override
    public float getLimitedMaxHealth() {
        return provider.getMaxHealth() - getFrostburn();
    }

    @Override
    public float getFrostburn() {
        return frostburn;
    }

    @Override
    public void setFrostburn(float newAmount, boolean limitAmount, boolean shouldSync) {
        this.frostburn = limitAmount ? Math.clamp(newAmount, 0, getMaxAllowedFrostburn()) : newAmount;
        if (shouldSync) {
            sync();
        }
    }

    @Override
    public void forceFrostburn(float newFrostburnAmount, boolean shouldSync) {
        newFrostburnAmount = Math.clamp(newFrostburnAmount, 0, getMaxAllowedFrostburn());
        if (newFrostburnAmount > getFrostburn()) {
            setPhase(Phase.INCREASE);
        }

        if (!provider.level().isClientSide() && newFrostburnAmount > getFrostburn()) {
            float maximumHealthAfterFreeze = provider.getMaxHealth() - newFrostburnAmount;
            if (provider.getHealth() > maximumHealthAfterFreeze) {
                float damageAmount = provider.getHealth() - maximumHealthAfterFreeze;
                provider.hurt(
                        TitanFabricDamageTypes.of(provider.level(), TitanFabricDamageTypes.FROSTBURN),
                        damageAmount
                );
                // Damage may be rejected by invulnerability frames or another damage hook.
                // Frozen health is state, not healing, so keep the authoritative health
                // value in lockstep with the amount that is hidden by Frostburn.
                if (provider.getHealth() > maximumHealthAfterFreeze) {
                    provider.setHealth(maximumHealthAfterFreeze);
                }
            }
        }

        this.frostburn = newFrostburnAmount;

        if (shouldSync) {
            this.sync();
        }
    }

    @Override
    public float getFrostburnLimit() {
        return frostburnLimit;
    }

    @Override
    public void setFrostburnLimit(float limit, boolean shouldSync) {
        if (limit > this.frostburnLimit) {
            this.setPhase(Phase.INCREASE);
        }

        this.frostburnLimit = Math.clamp(
                limit,
                0,
                getMaxAllowedFrostburn()
        );
    }

    @Override
    public Phase getPhase() {
        return this.currentPhase;
    }

    @Override
    public void setPhase(Phase phase) {
        this.currentPhase = phase;
    }

    @Override
    public boolean shouldMaintainFrostburn() {
        if (this.getFrostburnTickSpeedIncrease() <= 0) return true;

        if (provider.hasEffect(TitanFabricStatusEffects.FROSTBURN)) return true;

        return false;
    }

    @Override
    public void equipmentChange(LivingEntity user, ItemStack oldStack, ItemStack newStack) {
        float oldHp = user.getHealth();
        float newHp = oldHp;

        if (!(oldStack.getItem() instanceof LegendArmorItem)
                && newStack.getItem() instanceof LegendArmorItem newItem) {
            newHp += newItem.getExtraValue();
        } else if (oldStack.getItem() instanceof LegendArmorItem oldItem
                && !(newStack.getItem() instanceof LegendArmorItem)) {
            newHp = Math.max(0, newHp - oldItem.getExtraValue());
        } else return;

        if (oldHp > newHp && !user.level().isClientSide()) {
            forceFrostburn(getFrostburn(), true);
            setFrostburnLimit(getFrostburn(), true);
        }
    }

    @Override
    public void sync() {
        TitanFabricComponents.FROSTBURN.sync(provider);
    }

    @Override
    public boolean shouldSyncWith(ServerPlayer player) {
        if (player.equals(provider)) return true;

        MinecraftServer server = player.level().getServer();
        if (server == null) return false;

        int viewDistance = server.getPlayerList().getViewDistance();
        return player.distanceToSqr(provider) <= viewDistance * viewDistance;
    }

    @Override
    public void serverTick() {
        if (this.frostburnTickSpeedIncrease == 0 && this.frostburnTickSpeedDecrease == 0) {
            return;
        }

        this.tick++;

        if (getPhase().equals(Phase.INCREASE)) {
            if (this.tick % this.frostburnTickSpeedIncrease != 0) {
                return;
            }

            if (getFrostburn() != getFrostburnLimit() || getMissingHealth() < getFrostburn()) {
                float changeAmount = getFrostburn() > getFrostburnLimit()
                        ? -CHANGE_AMOUNT
                        : CHANGE_AMOUNT;

                this.forceFrostburn(getFrostburn() + changeAmount, true);

                if (getFrostburn() == getFrostburnLimit()) {
                    this.setPhase(Phase.DECREASE);
                }
            }

            return;
        }

        if (getPhase().equals(Phase.DECREASE)) {
            if (this.tick % this.frostburnTickSpeedDecrease != 0) {
                return;
            }

            if (!shouldMaintainFrostburn()) {
                this.setFrostburn(
                        this.getFrostburn() - CHANGE_AMOUNT,
                        true,
                        true
                );

                if (getFrostburn() == 0) {
                    setFrostburnLimit(0, true);
                    setPhase(Phase.INCREASE);
                }
            }
        }
    }

    @Override
    public void readData(ValueInput input) {
        input.child("frostburn").ifPresent(frostburnData -> {

            this.setFrostburn(
                    frostburnData.getFloatOr("currentFrostburn", 0.0f),
                    false,
                    false
            );

            this.setFrostburnLimit(
                    frostburnData.getFloatOr("limit", 0.0f),
                    true
            );

            this.setFrostburnTickSpeedIncrease(
                    frostburnData.getIntOr("tickSpeedIncrease", 0)
            );

            this.setFrostburnTickSpeedDecrease(
                    frostburnData.getIntOr("tickSpeedDecrease", 0)
            );

            this.setPhase(
                    Phase.values()[frostburnData.getIntOr("phase", 0)]
            );
        });
    }

    @Override
    public void writeData(ValueOutput output) {
        ValueOutput frostburnNbt = output.child("frostburn");

        frostburnNbt.putFloat(
                "currentFrostburn",
                this.getFrostburn()
        );

        frostburnNbt.putFloat(
                "limit",
                this.getFrostburnLimit()
        );

        frostburnNbt.putInt(
                "tickSpeedIncrease",
                this.getFrostburnTickSpeedIncrease()
        );

        frostburnNbt.putInt(
                "tickSpeedDecrease",
                this.getFrostburnTickSpeedDecrease()
        );

        frostburnNbt.putInt(
                "phase",
                this.getPhase().ordinal()
        );

    }

    @Override
    public void writeSyncPacket(
            RegistryFriendlyByteBuf buf,
            ServerPlayer recipient
    ) {
        buf.writeFloat(this.getFrostburn());
    }

    @Override
    public void applySyncPacket(RegistryFriendlyByteBuf buf) {
        this.setFrostburn(buf.readFloat(), false, false);
    }
}
