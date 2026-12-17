package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.fabric.api.item.v1.FabricItemStack;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.effect.ImmunityEffect;
import net.shirojr.titanfabric.init.TitanFabricGamerules;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.init.TitanFabricStatusEffects;
import net.shirojr.titanfabric.item.custom.spear.TitanFabricSpearItem;
import net.shirojr.titanfabric.util.effects.OverpoweredEnchantmentsHelper;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements FabricItemStack {

    @Inject(method = "getTooltip", at = @At("RETURN"))
    public void getTooltip(Item.TooltipContext context, @Nullable Player player, TooltipFlag type, CallbackInfoReturnable<List<Component>> cir) {
        ItemStack stack = (ItemStack)(Object)this;
        if (stack == null) return;
        Item item = stack.getItem();
        if (item == TitanFabricItems.LEGEND_SWORD || item == TitanFabricItems.LEGEND_GREATSWORD || item == TitanFabricItems.LEGEND_HELMET ||
                item == TitanFabricItems.LEGEND_CHESTPLATE || item == TitanFabricItems.LEGEND_LEGGINGS || item == TitanFabricItems.LEGEND_BOOTS ||
                item == TitanFabricItems.TITAN_CROSSBOW || item == TitanFabricItems.LEGEND_BOW || item == TitanFabricItems.LEGEND_SHIELD ||
                item == TitanFabricItems.LEGEND_SPEAR) {
            cir.getReturnValue().removeIf(text -> text.getString().equals(Component.translatable("item.unbreakable").withStyle(ChatFormatting.BLUE).getString()));
        }
    }

    @Inject(method = "appendAttributeModifierTooltip", at = @At("HEAD"), cancellable = true)
    private void appendAttributeModifierTooltip(Consumer<Component> textConsumer, @Nullable Player player, Holder<Attribute> attribute, AttributeModifier modifier, CallbackInfo ci) {
        String name = modifier.toString();
        if (name.contains("crit")) {
            double d = modifier.amount();
            textConsumer.accept(CommonComponents.space().append(Component.translatable(
                    "attribute.modifier.equals." + modifier.operation().id(),
                    ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(d),
                    Component.translatable(attribute.value().getDescriptionId())
            ).withStyle(ChatFormatting.DARK_GREEN)));
            ItemStack stack = (ItemStack) (Object) this;
            if (stack.getItem() instanceof TitanFabricSpearItem spear) {
                textConsumer.accept(CommonComponents.space().append(Component.translatable(
                        "tooltip.titanfabric.spear.range_modifier",
                        String.format(Locale.ROOT, "%.2f", spear.getTier().rangeModifier())
                ).withStyle(ChatFormatting.DARK_GREEN)));
                textConsumer.accept(CommonComponents.space().append(Component.translatable(
                        "tooltip.titanfabric.spear.effective_range",
                        spear.getTier().range()
                ).withStyle(ChatFormatting.DARK_GREEN)));
            }
            ci.cancel();
        }
    }

    @ModifyExpressionValue(method = "damage(ILnet/minecraft/server/world/ServerWorld;Lnet/minecraft/server/network/ServerPlayerEntity;Ljava/util/function/Consumer;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;isDamageable()Z"))
    private boolean titanfabric$avoidDamage(boolean original, @Local(argsOnly = true) ServerPlayer player) {
        if (player == null) return original;
        if (player.hasEffect(TitanFabricStatusEffects.INDESTRUCTIBILITY)) {
            return false;
        }
        var stack = (ItemStack) (Object) this;
        if(stack.getMaxDamage() <= 0) return false;
        return original;
    }

    @Inject(method = "getRarity", at = @At("HEAD"), cancellable = true)
    private void getRarity(CallbackInfoReturnable<Rarity> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        if(OverpoweredEnchantmentsHelper.isOverpowered(stack)) {
            cir.setReturnValue(Rarity.EPIC);
        }
    }

    @ModifyVariable(method = "appendAttributeModifierTooltip", at = @At(value = "STORE", ordinal = 0), ordinal = 0)
    private double modifyDVariable(double d, Consumer<Component> textConsumer, @Nullable Player player, Holder<Attribute> attribute, AttributeModifier modifier) {
        if (!(attribute.is(Attributes.ATTACK_DAMAGE) && modifier.is(Item.BASE_ATTACK_DAMAGE_ID))) return d;

        ItemStack stack = (ItemStack)(Object)this;

        var enchantments = stack.getEnchantments();
        var sharpnessLevel = 0;

        for (var entry : enchantments.keySet()) {
            if (entry.is(Enchantments.SHARPNESS)) {
                sharpnessLevel = enchantments.getLevel(entry);
                break;
            }
        }

        if (sharpnessLevel > 0) {
            return d + sharpnessLevel;
        }

        return d;
    }

    @Inject(at = @At("HEAD"), method = "finishUsing")
    private void titanfabric$finishUsing(Level world, LivingEntity user, CallbackInfoReturnable<ItemStack> info) {
        if (((ItemStack) (Object) this).getItem() == Items.GOLDEN_APPLE && user.getCommandSenderWorld() != null && user.getCommandSenderWorld().getGameRules().getBoolean(TitanFabricGamerules.LEGACY_ABSORPTION)) {
            if (user.hasEffect(MobEffects.ABSORPTION)) {
                MobEffectInstance absorptionEffect = user.getEffect(MobEffects.ABSORPTION);
                if (absorptionEffect != null) {
                    int remainingDuration = absorptionEffect.getDuration();
                    user.removeEffect(MobEffects.ABSORPTION);
                    user.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, remainingDuration, absorptionEffect.getAmplifier()));
                }
            }
        }
        if(((ItemStack) (Object) this).getItem() == Items.MILK_BUCKET) {
            ImmunityEffect.resetImmunity(user);
        }
    }
}

