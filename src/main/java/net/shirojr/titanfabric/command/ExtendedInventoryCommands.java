package net.shirojr.titanfabric.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.shirojr.titanfabric.cca.component.ExtendedInventoryComponent;
import net.shirojr.titanfabric.network.packet.ExtendedInventoryOpenPacket;
import net.shirojr.titanfabric.screen.handler.ExtendedInventoryScreenHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class ExtendedInventoryCommands implements CommandRegistrationCallback {
    private static final SimpleCommandExceptionType NOT_ELIGIBLE =
            new SimpleCommandExceptionType(Component.literal("Target doesn't hold Extended Inventories"));
    private static final SimpleCommandExceptionType NOT_A_VIEWER =
            new SimpleCommandExceptionType(Component.literal("Command User can't view Screens"));

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext commandRegistryAccess, Commands.CommandSelection registrationEnvironment) {
        dispatcher.register(literal("saveinventory")
                .executes(ExtendedInventoryCommands::viewSelf)
                .then(literal("target")
                        .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                        .then(argument("entity", EntityArgument.entity())
                                .executes(ExtendedInventoryCommands::viewOther)
                        )
                )
                .then(literal("global")
                        .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                        .executes(ExtendedInventoryCommands::viewGlobal)
                )
        );
    }

    private static int viewGlobal(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            throw NOT_A_VIEWER.create();
        }
        return view(player, null);
    }

    private static int viewSelf(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            throw NOT_ELIGIBLE.create();
        }
        return view(player, player);
    }

    private static int viewOther(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayer();
        Entity entity = EntityArgument.getEntity(context, "entity");

        if (player == null) {
            throw NOT_A_VIEWER.create();
        }
        if (!(entity instanceof LivingEntity target)) {
            throw NOT_ELIGIBLE.create();
        }
        return view(player, target);
    }

    private static int view(ServerPlayer opener, @Nullable LivingEntity target) {
        ExtendedInventoryComponent inventoryComponent;
        if (target == null) {
            inventoryComponent = ExtendedInventoryComponent.getGlobal(opener.level());
        } else {
            inventoryComponent = ExtendedInventoryComponent.getTeamOrEntity(target);
        }

        opener.openMenu(new ExtendedMenuProvider<ExtendedInventoryOpenPacket>() {
            @Override
            public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
                return new ExtendedInventoryScreenHandler(syncId, playerInventory, inventoryComponent);
            }

            @Override
            public Component getDisplayName() {
                return inventoryComponent.getHeaderText();
            }

            @Override
            public ExtendedInventoryOpenPacket getScreenOpeningData(ServerPlayer serverPlayerEntity) {
                return new ExtendedInventoryOpenPacket(opener.getId(), Optional.ofNullable(target).map(Entity::getId));
            }
        });
        return Command.SINGLE_SUCCESS;
    }
}
