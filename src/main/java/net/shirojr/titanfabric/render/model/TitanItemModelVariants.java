package net.shirojr.titanfabric.render.model;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.data.BackPackContent;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.item.custom.TitanFabricArrowItem;
import net.shirojr.titanfabric.item.custom.bow.TitanCrossBowItem;
import net.shirojr.titanfabric.item.custom.misc.BackPackItem;
import net.shirojr.titanfabric.util.effects.EffectHelper;
import net.shirojr.titanfabric.util.effects.WeaponEffect;
import net.shirojr.titanfabric.util.effects.WeaponEffectData;
import net.shirojr.titanfabric.util.effects.WeaponEffectType;
import net.shirojr.titanfabric.util.items.MultiBowHelper;
import net.shirojr.titanfabric.util.items.SelectableArrow;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

/** Evaluates the mod's ordered model variants using 26.4's item model property API. */
@Environment(EnvType.CLIENT)
public record TitanItemModelVariants(List<Variant> variants) implements SelectItemModelProperty<String> {
    public static final MapCodec<TitanItemModelVariants> CODEC = Variant.CODEC.codec().listOf()
            .fieldOf("variants").xmap(TitanItemModelVariants::new, TitanItemModelVariants::variants);
    public static final SelectItemModelProperty.Type<TitanItemModelVariants, String> TYPE =
            SelectItemModelProperty.Type.create(CODEC, Codec.STRING);

    public static void register() {
        Registry.register(BuiltInClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE,
                TitanFabric.getId("model_variants"), TYPE);
    }

    @Override
    @Nullable
    public String get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity,
                      int seed, ItemDisplayContext context) {
        String result = null;
        for (Variant variant : variants) {
            if (variant.matches(stack, entity)) result = variant.model();
        }
        return result;
    }

    @Override
    public Codec<String> valueCodec() {
        return Codec.STRING;
    }

    @Override
    public SelectItemModelProperty.Type<TitanItemModelVariants, String> type() {
        return TYPE;
    }

    public record Variant(Map<String, Float> predicate, String model) {
        public static final MapCodec<Variant> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.unboundedMap(Codec.STRING, Codec.FLOAT).fieldOf("predicate").forGetter(Variant::predicate),
                Codec.STRING.fieldOf("model").forGetter(Variant::model)
        ).apply(instance, Variant::new));

        boolean matches(ItemStack stack, @Nullable LivingEntity entity) {
            for (var entry : predicate.entrySet()) {
                if (value(entry.getKey(), stack, entity) < entry.getValue()) return false;
            }
            return true;
        }
    }

    private static float value(String name, ItemStack stack, @Nullable LivingEntity entity) {
        return switch (name) {
            case "effect" -> effect(stack, stack.is(TitanFabricItems.ESSENCE)
                    || stack.is(TitanFabricItems.EFFECT_ARROW) ? WeaponEffectType.INNATE_EFFECT : WeaponEffectType.ADDITIONAL_EFFECT);
            case "strength" -> EffectHelper.getEffectStrength(stack, WeaponEffectType.ADDITIONAL_EFFECT) * 0.1f;
            case "pulling", "throwing", "blocking" -> isUsing(stack, entity) ? 1.0f : 0.0f;
            case "pull" -> isUsing(stack, entity)
                    ? (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20.0f : 0.0f;
            case "arrows" -> entity == null ? 0.0f : MultiBowHelper.getArrowCount(entity) * 0.1f;
            case "handle" -> selectedArrowEffect(stack, entity);
            case "charged" -> charged(stack);
            case "filled" -> filled(stack);
            default -> color(name, stack);
        };
    }

    private static boolean isUsing(ItemStack stack, @Nullable LivingEntity entity) {
        return entity != null && entity.isUsingItem() && entity.getUseItem() == stack;
    }

    private static float effect(ItemStack stack, WeaponEffectType type) {
        return WeaponEffectData.get(stack, type).map(data -> effectValue(data.weaponEffect())).orElse(0.0f);
    }

    private static float selectedArrowEffect(ItemStack stack, @Nullable LivingEntity entity) {
        if (!(entity instanceof Player player) || !(stack.getItem() instanceof SelectableArrow)) return 0.0f;
        ItemStack arrow = SelectableArrow.getSelectedArrowStack(stack, player);
        if (arrow == null || !(arrow.getItem() instanceof TitanFabricArrowItem)) return 0.0f;
        return effect(arrow, WeaponEffectType.INNATE_EFFECT);
    }

    private static float effectValue(@Nullable WeaponEffect effect) {
        if (effect == null) return 0.0f;
        return switch (effect) {
            case BLIND -> 0.1f;
            case FIRE -> 0.2f;
            case POISON -> 0.3f;
            case WEAK -> 0.4f;
            case WITHER -> 0.5f;
        };
    }

    private static float charged(ItemStack stack) {
        if (!(stack.getItem() instanceof TitanCrossBowItem)) return 0.0f;
        List<ItemStack> projectiles = TitanCrossBowItem.getLoadedProjectiles(stack);
        if (projectiles.isEmpty()) return 0.0f;
        ItemStack projectile = projectiles.getFirst();
        if (projectile.is(Items.SPECTRAL_ARROW)) return 0.1f;
        if (projectile.getItem() instanceof PotionItem) return 0.2f;
        return 1.0f;
    }

    private static float filled(ItemStack stack) {
        if (!(stack.getItem() instanceof BackPackItem)) return 0.0f;
        BackPackContent content = stack.get(TitanFabricDataComponents.BACKPACK_CONTENT);
        if (content == null) return 0.0f;
        for (ItemStack item : content.getItems()) {
            if (!item.isEmpty() && !item.is(TitanFabricItems.BACKPACK_BIG)) return 1.0f;
        }
        return 0.0f;
    }

    private static float color(String name, ItemStack stack) {
        DyeColor color = stack.get(DataComponents.BASE_COLOR);
        return color != null && color.getName().equals(name) ? 1.0f : 0.0f;
    }
}
