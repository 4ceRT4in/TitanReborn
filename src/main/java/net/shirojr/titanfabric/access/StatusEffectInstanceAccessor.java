package net.shirojr.titanfabric.access;

import net.minecraft.world.effect.MobEffectInstance;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

public interface StatusEffectInstanceAccessor {

    void titanfabric$setPreviousStatusEffect(@Nullable MobEffectInstance statusEffectInstance);

    @Nullable
    MobEffectInstance titanfabric$getPreviousStatusEffect();

    void titanfabric$setDuration(int duration);

}
