package net.shirojr.titanfabric.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.shirojr.titanfabric.cca.component.FrostburnComponent;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class FrostburnCommands implements CommandRegistrationCallback {
    private static final SimpleCommandExceptionType NOT_APPLICABLE =
            new SimpleCommandExceptionType(Component.literal("Only LivingEntity allowed as Target"));

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext commandRegistryAccess, Commands.CommandSelection registrationEnvironment) {
        dispatcher.register(literal("frostburn").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(literal("force")
                        .then(argument("entity", EntityArgument.entity())
                                .then(argument("value", FloatArgumentType.floatArg(0))
                                        .executes(FrostburnCommands::forceFrostburn)
                                )
                        )
                )
                .then(literal("limit")
                        .then(argument("entity", EntityArgument.entity())
                                .then(argument("value", FloatArgumentType.floatArg(0))
                                        .executes(FrostburnCommands::setLimitFrostburn)
                                )
                        )
                )
                .then(literal("speed")
                        .then(argument("entity", EntityArgument.entity())
                                .executes(FrostburnCommands::printFrostburnSpeed)
                                .then(argument("ticks", IntegerArgumentType.integer(0))
                                        .then(argument("phase", FrostburnComponent.Phase.PhaseArgumentType.phase().toBrigadier())
                                                .executes(FrostburnCommands::setFrostburnTickSpeed)
                                        )
                                )
                        )
                )
                .then(literal("print")
                        .then(argument("entity", EntityArgument.entity())
                                .executes(FrostburnCommands::print)
                        )
                )
        );
    }

    private static int forceFrostburn(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        if (!(EntityArgument.getEntity(context, "entity") instanceof LivingEntity target)) {
            throw NOT_APPLICABLE.create();
        }
        float frostburn = FloatArgumentType.getFloat(context, "value");

        FrostburnComponent targetFrostburnComponent = FrostburnComponent.get(target);
        targetFrostburnComponent.forceFrostburn(frostburn, true);

        context.getSource().sendSuccess(() -> Component.literal("Forced Frostburn to " + frostburn), true);

        return Command.SINGLE_SUCCESS;
    }

    private static int setLimitFrostburn(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        if (!(EntityArgument.getEntity(context, "entity") instanceof LivingEntity target)) {
            throw NOT_APPLICABLE.create();
        }
        float frostburn = FloatArgumentType.getFloat(context, "value");

        FrostburnComponent targetFrostburnComponent = FrostburnComponent.get(target);
        targetFrostburnComponent.setFrostburnLimit(frostburn, true);

        context.getSource().sendSuccess(() -> Component.literal("Set Frostburn Target Limit to " + frostburn), true);

        return Command.SINGLE_SUCCESS;
    }

    private static int setFrostburnTickSpeed(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        if (!(EntityArgument.getEntity(context, "entity") instanceof LivingEntity target)) {
            throw NOT_APPLICABLE.create();
        }
        int tickSpeed = IntegerArgumentType.getInteger(context, "ticks");
        FrostburnComponent.Phase phase = FrostburnComponent.Phase.PhaseArgumentType.getPhase(context, "phase");
        FrostburnComponent targetFrostburnComponent = FrostburnComponent.get(target);
        switch (phase) {
            case INCREASE -> targetFrostburnComponent.setFrostburnTickSpeedIncrease(tickSpeed);
            case DECREASE -> targetFrostburnComponent.setFrostburnTickSpeedDecrease(tickSpeed);
        }

        context.getSource().sendSuccess(() -> Component.literal("Set Frostburn Tick Speed to " + tickSpeed), true);

        return Command.SINGLE_SUCCESS;
    }

    private static int printFrostburnSpeed(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        if (!(EntityArgument.getEntity(context, "entity") instanceof LivingEntity target)) {
            throw NOT_APPLICABLE.create();
        }
        FrostburnComponent frostburnComponent = FrostburnComponent.get(target);
        context.getSource().sendSuccess(
                () -> Component.literal(target.getScoreboardName()).append(Component.literal(": %s increase ticks".formatted(frostburnComponent.getFrostburnTickSpeedIncrease()))),
                true
        );
        context.getSource().sendSuccess(
                () -> Component.literal(target.getScoreboardName()).append(Component.literal(": %s decrease ticks".formatted(frostburnComponent.getFrostburnTickSpeedDecrease()))),
                true
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int print(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        if (!(EntityArgument.getEntity(context, "entity") instanceof LivingEntity target)) {
            throw NOT_APPLICABLE.create();
        }
        FrostburnComponent frostburnComponent = FrostburnComponent.get(target);

        context.getSource().sendSuccess(() -> Component.literal("[%s]:".formatted(target.getScoreboardName())).withStyle(ChatFormatting.BLUE), true);
        context.getSource().sendSuccess(() -> Component.literal("Frostburn: " + frostburnComponent.getFrostburn()), true);
        context.getSource().sendSuccess(() -> Component.literal("Frostburn Target Limit: " + frostburnComponent.getFrostburnLimit()), true);
        context.getSource().sendSuccess(() -> Component.literal("Frostburn phase: " + frostburnComponent.getPhase()), true);
        context.getSource().sendSuccess(() -> Component.literal("Maintains or increases Frostburn: " + frostburnComponent.shouldMaintainFrostburn()), true);
        return Command.SINGLE_SUCCESS;
    }
}
