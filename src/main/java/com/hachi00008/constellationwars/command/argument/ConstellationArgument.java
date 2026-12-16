package com.hachi00008.constellationwars.command.argument;

import com.hachi00008.constellationwars.constellation.ConstellationTypes;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ConstellationArgument implements CustomArgumentType<@NotNull ConstellationTypes, @NotNull String> {
    private static final DynamicCommandExceptionType ERROR_CONSTELLATION_TYPE =
            new DynamicCommandExceptionType(name ->
                    MessageComponentSerializer.message().serialize(Component.text(name + "という能力は存在しません")));

    @Override
    public @NotNull ConstellationTypes parse(StringReader reader) throws CommandSyntaxException {
        try {
            return ConstellationTypes.valueOf(reader.readUnquotedString().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw ERROR_CONSTELLATION_TYPE.create(reader.readUnquotedString());
        }
    }

    @Override
    public ArgumentType<@NotNull String> getNativeType() {
        return StringArgumentType.word();
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        for (ConstellationTypes constellationType : ConstellationTypes.values()) {
            String name = constellationType.name().toLowerCase();
            builder.suggest(name);
        }
        return builder.buildFuture();
    }
}
