package net.shirojr.titanfabric.util.effects;

import com.mojang.serialization.Codec;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

public enum WeaponEffect {
    BLIND("blind", MobEffects.NIGHT_VISION, MobEffects.BLINDNESS, 0x23307C),
    FIRE("fire", MobEffects.FIRE_RESISTANCE, null, 16750848),
    POISON("poison", MobEffects.POISON, new PotionContents(Potions.POISON).getColor()),
    WEAK("weak", MobEffects.WEAKNESS, new PotionContents(Potions.WEAKNESS).getColor()),
    WITHER("wither", MobEffects.INSTANT_DAMAGE, MobEffects.WITHER, 0x0D0D0D);

    public static final int MAX_LEVEL = 2;

    private final String id;
    private final Holder<MobEffect> ingredientEffect;
    private final Holder<MobEffect> outputEffect;
    private final int color;

    private static final Map<String, WeaponEffect> BY_ID = new HashMap<>();

    static {
        for (WeaponEffect effect : values()) {
            BY_ID.put(effect.id, effect);
        }
    }

    WeaponEffect(String id, Holder<MobEffect> ingredientEffect, Holder<MobEffect> outputEffect, int color) {
        this.id = id;
        this.ingredientEffect = ingredientEffect;
        this.outputEffect = outputEffect;
        this.color = color;
    }

    WeaponEffect(String id, Holder<MobEffect> effect, int color) {
        this(id, effect, effect, color);
    }

    public static final Codec<WeaponEffect> CODEC = Codec.STRING.xmap(WeaponEffect::byId, WeaponEffect::getId);
    public static final StreamCodec<RegistryFriendlyByteBuf, WeaponEffect> PACKET_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, WeaponEffect::getId,
            WeaponEffect::byId
    );

    /**
     * Get ID for the Weapon effect
     *
     * @return string representation of the Weapon Effect
     */
    public String getId() {
        return this.id;
    }

    public static WeaponEffect byId(String id) {
        return BY_ID.get(id);
    }

    @Nullable
    public Holder<MobEffect> getIngredientEffect() {
        return this.ingredientEffect;
    }

    @Nullable
    public Holder<MobEffect> getOutputEffect() {
        return this.outputEffect;
    }

    public Integer getColor() {
        return this.color;
    }

    /**
     * Get WeaponEffect from an ID
     *
     * @param id string representation of the Weapon Effect
     * @return Weapon Effect
     */
    @Nullable
    public static WeaponEffect getEffect(String id) {
        for (WeaponEffect entry : WeaponEffect.values()) {
            if (entry.id.equals(id)) return entry;
        }
        return null;
    }
}
