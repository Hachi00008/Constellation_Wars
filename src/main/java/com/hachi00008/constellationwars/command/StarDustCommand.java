package com.hachi00008.constellationwars.command;

import com.hachi00008.constellationwars.player.PlayerData;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import org.bukkit.entity.Player;

import java.util.List;

public class StarDustCommand {

    public LiteralCommandNode<CommandSourceStack> buildCommand(PlayerData playerData) {
        return Commands.literal("stardust")
                .then(Commands.literal("get")
                        .then(Commands.literal("current")
                                .then(Commands.argument("target", ArgumentTypes.player())
                                        .executes(context -> {
                                            executeGetCurrentStarDust(context, playerData);
                                            return Command.SINGLE_SUCCESS;
                                        })
                                )
                        )
                )
                .then(Commands.literal("add")
                        .then(Commands.argument("target", ArgumentTypes.player())
                                .then(Commands.argument("count", IntegerArgumentType.integer(0))
                                        .then(Commands.literal("current")
                                                .executes(context -> {
                                                    executeAddCurrentStarDust(context, playerData);
                                                    return Command.SINGLE_SUCCESS;
                                                }))
                                )
                        )
                )
                .then(Commands.literal("remove")
                        .then(Commands.argument("target", ArgumentTypes.player())
                                .then(Commands.argument("count", IntegerArgumentType.integer(0))
                                        .then(Commands.literal("current")
                                                .executes(context -> {
                                                    executeRemoveCurrentStarDust(context, playerData);
                                                    return Command.SINGLE_SUCCESS;
                                                })
                                        )
                                )
                        )
                )
                .build();
    }

    private void executeGetCurrentStarDust(CommandContext<CommandSourceStack> context, PlayerData playerData) throws CommandSyntaxException {
        PlayerSelectorArgumentResolver resolver = context.getArgument("target", PlayerSelectorArgumentResolver.class);
        List<Player> targets = resolver.resolve(context.getSource());

        for (Player target : targets) {
            context.getSource().sendSuccess(ComponentLike.unbox(Component.text("v: " + playerData.getCurrentStarDust(target))));
        }
    }

    private void executeAddCurrentStarDust(CommandContext<CommandSourceStack> context, PlayerData playerData) throws CommandSyntaxException {
        PlayerSelectorArgumentResolver resolver = context.getArgument("target", PlayerSelectorArgumentResolver.class);
        List<Player> targets = resolver.resolve(context.getSource());
        int value = IntegerArgumentType.getInteger(context, "count");

        for (Player target : targets) {
            playerData.addStarDust(target, value);
        }

        context.getSource().sendSuccess(ComponentLike.unbox(Component.text(targets.size() + " 名のプレイヤーにリソース " + value + " を追加しました")));
    }

    private void executeRemoveCurrentStarDust(CommandContext<CommandSourceStack> context, PlayerData playerData) throws CommandSyntaxException {
        PlayerSelectorArgumentResolver resolver = context.getArgument("target", PlayerSelectorArgumentResolver.class);
        List<Player> targets = resolver.resolve(context.getSource());
        int value = IntegerArgumentType.getInteger(context, "count");

        for (Player target : targets) {
            playerData.removeStarDust(target, value);
        }

        context.getSource().sendSuccess(ComponentLike.unbox(Component.text(targets.size() + " 名のプレイヤーからリソース " + value + " を削除しました")));
    }
}
