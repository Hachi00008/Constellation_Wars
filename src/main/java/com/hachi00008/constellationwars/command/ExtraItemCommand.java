package com.hachi00008.constellationwars.command;

import com.hachi00008.constellationwars.item.ConstellationItem;
import com.mojang.brigadier.Command;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ExtraItemCommand {
    public static void register(Commands register) {
        register.register(
                Commands.literal("extra-item")
                        .requires(source -> source.getSender().hasPermission("constellation.extra_item"))
                        .then(Commands.literal("skillitem").executes(ctx -> give(ctx.getSource().getSender(), ConstellationItem.SKILL_ITEM)))
                        .build(),
                "Extra Item Give Command(ConstellationWas)"
        );
    }

    private static int give(CommandSender sender, ItemStack itemStack) {
        if (!(sender instanceof Player player)) return 0;

        player.give(itemStack);
        return Command.SINGLE_SUCCESS;
    }
}
