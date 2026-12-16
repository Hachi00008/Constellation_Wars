package com.hachi00008.constellationwars.command;

import com.hachi00008.constellationwars.ConstellationWars;
import com.hachi00008.constellationwars.command.argument.ConstellationArgument;
import com.hachi00008.constellationwars.constellation.Constellation;
import com.hachi00008.constellationwars.constellation.ConstellationManager;
import com.hachi00008.constellationwars.constellation.ConstellationRegistry;
import com.hachi00008.constellationwars.constellation.ConstellationTypes;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class ConstellationCommand {
    public static void register(Commands register) {
        register.register(
                Commands.literal("constellation")
                        .requires(source -> source.getSender().hasPermission("constellation_wars.constellation"))
                        .then(Commands.literal("list").executes(ctx -> list(ctx.getSource().getSender())))
                        .then(Commands.literal("get")
                                .executes(ConstellationCommand::get)
                                .then(Commands.argument("target", ArgumentTypes.player())
                                        .executes(ConstellationCommand::get)))
                        .then(Commands.literal("set")
                                .then(Commands.argument("constellation", new ConstellationArgument())
                                        .executes(ConstellationCommand::set)
                                        .then(Commands.argument("targets", ArgumentTypes.players())
                                                .executes(ConstellationCommand::set)
                                        )))
                        .then(Commands.literal("reset")
                                .executes(ConstellationCommand::reset)
                                .then(Commands.argument("targets", ArgumentTypes.players())
                                        .executes(ConstellationCommand::reset)
                                ))
                        .build(),
                "Constellation Command"
        );
    }

    private static ConstellationManager getConstellationManager() {
        return ConstellationWars.get().getConstellationWarsManager().getConstellationManager();
    }

    private static int list(CommandSender sender) {
        if (!(sender instanceof Player player)) return 0;
        player.sendMessage(Component.text("Constellations (" + ConstellationRegistry.getSize() + "):").color(NamedTextColor.AQUA));
        for (ConstellationTypes constellationType : ConstellationRegistry.getTypes()) {
            player.sendMessage(Component.text(" - ").append(constellationType.getLabel()).append(Component.text(" " + constellationType.toString().toLowerCase())));
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int get(CommandContext<CommandSourceStack> context) {
        Player target = null;
        final CommandSender sender = context.getSource().getSender();
        try {
            final PlayerSelectorArgumentResolver targetResolver = context.getArgument("target", PlayerSelectorArgumentResolver.class);
            target = targetResolver.resolve(context.getSource()).getFirst();
        } catch (Exception e) {
            if (sender instanceof Player sendPlayer) target = sendPlayer;
        }

        if (target == null) return Command.SINGLE_SUCCESS;

        Constellation constellation = getConstellationManager().getConstellation(target);
        if (constellation == null) {
            sender.sendMessage(target.displayName().append(Component.text("は能力を持っていません")));
            return 0;
        } else {
            sender.sendMessage(target.displayName().append(Component.text(target.getName() + "の能力(星座)は").append(constellation.getType().getLabel()).append(Component.text("です"))));
        }

        return Command.SINGLE_SUCCESS;
    }

    private static int set(CommandContext<CommandSourceStack> context) {
        List<Player> targets = new ArrayList<>();
        final CommandSender sender = context.getSource().getSender();
        try {
            final PlayerSelectorArgumentResolver resolver = context.getArgument("target", PlayerSelectorArgumentResolver.class);
            targets = resolver.resolve(context.getSource());
        } catch (Exception e) {
            if (sender instanceof Player sendPlayer) {
                targets.add(sendPlayer);
            }
        }
        ConstellationTypes constellationType = context.getArgument("constellation", ConstellationTypes.class);

        for (final Player target : targets) {
            getConstellationManager().setConstellation(target, constellationType);
            Component constellationTypeMessage = constellationType.getLabel().color(NamedTextColor.GOLD);
            sender.sendMessage(target.displayName().append(Component.text("の能力(星座)を ")).append(constellationTypeMessage).append(Component.text(" に設定しました").color(NamedTextColor.WHITE)));
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int reset(CommandContext<CommandSourceStack> context) {
        List<Player> targets = new ArrayList<>();
        final CommandSender sender = context.getSource().getSender();
        try {
            final PlayerSelectorArgumentResolver resolver = context.getArgument("target", PlayerSelectorArgumentResolver.class);
            targets = resolver.resolve(context.getSource());
        } catch (Exception e) {
            if (sender instanceof Player sendPlayer) {
                targets.add(sendPlayer);
            }
        }

        ConstellationManager constellationManager = getConstellationManager();
        for (final Player target : targets) {
            constellationManager.resetConstellation(target);
            sender.sendMessage(target.displayName().append(Component.text(" の能力を削除しました")));
        }
        return Command.SINGLE_SUCCESS;
    }
}
