package net.shirojr.titanfabric.util.effects;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public enum ArmorPlateType implements StringRepresentable {
    CITRIN("citrin_armor_plating"),
    DIAMOND("diamond_armor_plating"),
    EMBER("ember_armor_plating"),
    NETHERITE("netherite_armor_plating"),
    LEGEND("legend_armor_plating");

    private final String id;

    ArmorPlateType(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    @Override
    public String getSerializedName() {
        return getId();
    }

    public static final Codec<ArmorPlateType> CODEC = StringRepresentable.fromEnum(ArmorPlateType::values);

    public static final StreamCodec<ByteBuf, ArmorPlateType> PACKET_CODEC = ByteBufCodecs.fromCodecTrusted(CODEC);
}
