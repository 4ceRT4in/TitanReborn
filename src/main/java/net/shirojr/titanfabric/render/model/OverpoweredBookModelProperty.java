package net.shirojr.titanfabric.render.model;

import com.mojang.serialization.MapCodec;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.util.effects.OverpoweredEnchantmentsHelper;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public record OverpoweredBookModelProperty() implements ConditionalItemModelProperty {
    public static final MapCodec<OverpoweredBookModelProperty> CODEC =
            MapCodec.unit(new OverpoweredBookModelProperty());

    public static void register() {
        Registry.register(BuiltInClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE,
                TitanFabric.getId("overpowered_book"), CODEC);
    }

    @Override
    public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity,
                       int seed, ItemDisplayContext context) {
        return OverpoweredEnchantmentsHelper.isOverpoweredEnchantmentBook(stack);
    }

    @Override
    public MapCodec<OverpoweredBookModelProperty> type() {
        return CODEC;
    }
}
