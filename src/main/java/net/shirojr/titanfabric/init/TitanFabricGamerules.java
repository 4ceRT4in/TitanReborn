package net.shirojr.titanfabric.init;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRules;
import net.shirojr.titanfabric.network.packet.ArmorHudOverlayPacket;
import net.shirojr.titanfabric.network.packet.DisableSwimmingPacket;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;
import java.util.Locale;

public interface TitanFabricGamerules {
    GameRule<Boolean> LEGACY_COMBAT = registerBooleanGamerule("TitanFabric.LegacyCombat", GameRuleCategory.PLAYER, true);
    GameRule<Boolean> LEGACY_ABSORPTION = registerBooleanGamerule("TitanFabric.LegacyAbsorption", GameRuleCategory.PLAYER, false);
    GameRule<Boolean> LEGACY_FOOD_REGENERATION = registerBooleanGamerule("TitanFabric.LegacyFoodRegeneration", GameRuleCategory.PLAYER, true);
    GameRule<Boolean> DISABLE_ELYTRA_BOOSTING = registerBooleanGamerule("TitanFabric.DisableElytraBoosting", GameRuleCategory.PLAYER, true);
    GameRule<Boolean> GREATSWORD_COOLDOWN = registerBooleanGamerule("TitanFabric.GreatSwordCooldown", GameRuleCategory.PLAYER, true);
    GameRule<Boolean> SELF_IGNITING_BARREL_BOMBS = registerBooleanGamerule("TitanFabric.SelfIgnitingBarrelBombs", GameRuleCategory.MISC, true);
    GameRule<Boolean> ARMOR_HUD_OVERLAY = registerBooleanGamerule(
            "TitanFabric.ArmorHudOverlay",
            GameRuleCategory.PLAYER,
            true,
            (server, rule) -> {
                boolean enabled = rule;
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    new ArmorHudOverlayPacket(enabled).sendPacket(player);
                }
            }
    );
    GameRule<Boolean> DISABLE_SWIMMING = registerBooleanGamerule(
            "TitanFabric.DisableSwimming",
            GameRuleCategory.PLAYER,
            true,
            (server, rule) -> {
                boolean enabled = rule;
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    new DisableSwimmingPacket(enabled).sendPacket(player);
                }
            }
    );
    GameRule<Boolean> DISABLE_FIRE_ENCHANTMENTS = registerBooleanGamerule(
            "TitanFabric.DisableFireEnchantments",
            GameRuleCategory.PLAYER,
            true
    );
    @SuppressWarnings("SameParameterValue")
    private static GameRule<Boolean> registerBooleanGamerule(String name, GameRuleCategory category, boolean defaultValue) {
        return GameRuleBuilder.forBoolean(defaultValue).category(category).buildAndRegister(ruleId(name));
    }

    @SuppressWarnings("SameParameterValue")
    private static GameRule<Boolean> registerBooleanGamerule(
            String name, GameRuleCategory category, boolean defaultValue,
            BiConsumer<MinecraftServer, Boolean> callback) {
        GameRule<Boolean> rule = registerBooleanGamerule(name, category, defaultValue);
        GameRuleEvents.changeCallback(rule).register((value, server) -> callback.accept(server, value));
        return rule;
    }

    @SuppressWarnings("SameParameterValue")
    private static GameRule<Integer> registerIntegerGamerule(
            String name, GameRuleCategory category, int defaultValue, @Nullable Integer min, @Nullable Integer max) {
        if (min != null) {
            if (max != null) {
                return GameRuleBuilder.forInteger(defaultValue).category(category).range(min, max).buildAndRegister(ruleId(name));
            }
            return GameRuleBuilder.forInteger(defaultValue).category(category).range(min, Integer.MAX_VALUE).buildAndRegister(ruleId(name));
        }
        if (max != null) {
            throw new IllegalArgumentException("Tried to register Integer Gamerule with max value and without min value");
        }
        return GameRuleBuilder.forInteger(defaultValue).category(category).buildAndRegister(ruleId(name));
    }

    private static Identifier ruleId(String oldName) {
        // The new registry accepts lowercase paths only. Old world rule values need migration.
        return Identifier.fromNamespaceAndPath("titanfabric", oldName.substring("TitanFabric.".length()).toLowerCase(Locale.ROOT));
    }

    static void initialize() {
        // static initialisation
    }

    static void syncArmorHudOverlay(ServerPlayer player) {
        boolean enabled = player.level().getGameRules().get(ARMOR_HUD_OVERLAY);
        new ArmorHudOverlayPacket(enabled).sendPacket(player);
    }

    static void syncDisableSwimming(ServerPlayer player) {
        boolean enabled = player.level().getGameRules().get(DISABLE_SWIMMING);
        new DisableSwimmingPacket(enabled).sendPacket(player);
    }
}
