package net.shirojr.titanfabric.util.effects;

import com.mojang.serialization.Codec;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public enum WeaponEffectType {
    INNATE_EFFECT("innate_effect_type"),
    ADDITIONAL_EFFECT("additional_effect_type");

    private final String nbtKey;

    private static final Map<String, WeaponEffectType> BY_KEY = new HashMap<>();

    static {
        for (WeaponEffectType type : values()) {
            BY_KEY.put(type.nbtKey, type);
        }
    }

    WeaponEffectType(String nbtKey) {
        this.nbtKey = nbtKey;
    }

    public static final Codec<WeaponEffectType> CODEC = Codec.STRING.xmap(WeaponEffectType::getType, WeaponEffectType::getNbtKey);
    public static final StreamCodec<RegistryFriendlyByteBuf, WeaponEffectType> PACKET_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, WeaponEffectType::getNbtKey,
            WeaponEffectType::getType
    );


    public String getNbtKey() {
        return nbtKey;
    }

    @Nullable
    public static WeaponEffectType getType(String key) {
        return BY_KEY.get(key);
    }
}
