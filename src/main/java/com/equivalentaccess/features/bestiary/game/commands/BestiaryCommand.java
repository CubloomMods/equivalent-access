package com.equivalentaccess.features.bestiary.game.commands;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureSettingsEntity;
import com.equivalentaccess.features.bestiary.domain.repositories.BestiaryRepository;
import com.equivalentaccess.features.bestiary.game.services.CreatureCatalogService;
import com.equivalentaccess.features.bestiary.game.services.SigilOffersService;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.shared.platform.commands.RootCommand;
import com.google.gson.Gson;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.ToIntBiFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** {@code /equivalentaccess bestiary edit|info}, for pack makers. */
public final class BestiaryCommand {
    /** Writes a setting's value as a file would. */
    private static final Gson GSON = new Gson();

    /** The settings the commands show and create. */
    private final BestiaryRepository repository;

    /** Each creature's price. */
    private final SigilOffersService offers;

    /** Commands over these settings and prices. */
    public BestiaryCommand(BestiaryRepository repository, SigilOffersService offers) {
        this.repository = repository;
        this.offers = offers;
    }

    /** Adds the subcommands, for operators. */
    public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                RootCommand.literal()
                        .then(
                                Commands.literal("bestiary")
                                        .requires(RootCommand::isOperator)
                                        .then(onCreature("edit", this::edit))
                                        .then(onCreature("info", this::info))
                                        .then(onCreature("reset", this::reset))
                                        .then(
                                                onNumber(
                                                        "price",
                                                        "coins",
                                                        Long.MAX_VALUE,
                                                        (source, creature, coins) ->
                                                                price(
                                                                        source,
                                                                        creature,
                                                                        Optional.of(coins),
                                                                        Optional.empty())))
                                        .then(
                                                onNumber(
                                                        "percent",
                                                        "percent",
                                                        Constants.Bestiary.MOST_PRICE_PERCENT,
                                                        (source, creature, percent) ->
                                                                price(
                                                                        source,
                                                                        creature,
                                                                        Optional.empty(),
                                                                        Optional.of(
                                                                                Math.toIntExact(
                                                                                        percent)))))));
    }

    /** What a command does with a creature and a number. */
    @FunctionalInterface
    private interface NumberRun {
        /** Runs the command; returns what the game counts as success. */
        int run(CommandSourceStack source, String creature, long number);
    }

    /** A literal that takes a creature and a whole number from 1 to {@code most}. */
    private static LiteralArgumentBuilder<CommandSourceStack> onNumber(
            String name, String argument, long most, NumberRun run) {
        ArgumentType<ResourceLocation> id = ResourceLocationArgument.id();
        return Commands.literal(name)
                .then(
                        Commands.argument("creature", id)
                                .suggests((c, b) ->
                                        SharedSuggestionProvider.suggest(
                                                CreatureCatalogService.ids(), b))
                                .then(
                                        Commands.argument(
                                                        argument, LongArgumentType.longArg(1, most))
                                                .executes(c -> {
                                                    String creature =
                                                            ResourceLocationArgument.getId(
                                                                            c, "creature")
                                                                    .toString();
                                                    if (missing(c.getSource(), creature)) return 0;
                                                    return run.run(
                                                            c.getSource(),
                                                            creature,
                                                            LongArgumentType.getLong(c, argument));
                                                })));
    }

    /** Says so, and returns true, when the game has no such creature. */
    private static boolean missing(CommandSourceStack source, String creature) {
        if (CreatureCatalogService.has(creature)) return false;
        source.sendFailure(Component.literal("No creature is called " + creature));
        return true;
    }

    /** Takes the price out of the creature's file, so that the layers below say it again. */
    private int reset(CommandSourceStack source, String creature) {
        return price(source, creature, Optional.empty(), Optional.empty());
    }

    /** Writes how the creature is priced and says what its sigil costs now. */
    private int price(
            CommandSourceStack source,
            String creature,
            Optional<Long> price,
            Optional<Integer> percent) {
        try {
            repository.price(creature, price, percent);
        } catch (IOException ex) {
            Constants.Mod.LOG.error("Could not write the price of {}", creature, ex);
            source.sendFailure(Component.translatable("command.equivalent_access.bestiary_file"));
            return 0;
        }
        long now = offers.offer(creature).price();
        Component shown = now > 0 ? CoinLabelsFormatter.readable(now) : Component.literal("none");
        source.sendSuccess(
                () ->
                        Component.translatable(
                                "command.equivalent_access.bestiary_priced", creature, shown),
                true);
        return 1;
    }

    /** A subcommand that takes a creature id and refuses an unknown one. */
    private static LiteralArgumentBuilder<CommandSourceStack> onCreature(
            String name, ToIntBiFunction<CommandSourceStack, String> run) {
        ArgumentType<ResourceLocation> id = ResourceLocationArgument.id();
        return Commands.literal(name)
                .then(
                        Commands.argument("creature", id)
                                .suggests((c, b) ->
                                        SharedSuggestionProvider.suggest(
                                                CreatureCatalogService.ids(), b))
                                .executes(c -> {
                                    String creature =
                                            ResourceLocationArgument.getId(c, "creature")
                                                    .toString();
                                    if (missing(c.getSource(), creature)) return 0;
                                    return run.applyAsInt(c.getSource(), creature);
                                }));
    }

    /** Creates the creature's file and says where it is. */
    private int edit(CommandSourceStack source, String creature) {
        try {
            String file = repository.create(creature);
            say(source, "Edit config/equivalent_access/" + file);
            return 1;
        } catch (IOException ex) {
            Constants.Mod.LOG.error("Could not make a file for {}", creature, ex);
            source.sendFailure(Component.translatable("command.equivalent_access.bestiary_file"));
            return 0;
        }
    }

    /** Lists a creature's settings and which layer set each. */
    private int info(CommandSourceStack source, String creature) {
        CreatureSettingsEntity settings = offers.settings(creature);
        Map<String, Enums.SettingSource> sources =
                repository.rules().sources(creature, repository.override(creature));
        long price = offers.offer(creature).price();
        say(source, creature);
        sources.forEach((name, from) -> {
            String value =
                    switch (name) {
                        case "shown" -> Boolean.toString(settings.shown());
                        case "sigil" -> Boolean.toString(settings.sigil());
                        case "price" -> "none";
                        case "kills" -> Integer.toString(settings.kills());
                        case "boss" -> Boolean.toString(settings.boss());
                        case "loot" -> settings.loot().name().toLowerCase(Locale.ROOT);
                        case "pricePercent" -> Integer.toString(settings.pricePercent());
                        case "profitPercent" -> Integer.toString(settings.profitPercent());
                        case "countedChance" -> Double.toString(settings.countedChance());
                        case "keep" -> GSON.toJson(settings.keep());
                        case "codeDrops" -> GSON.toJson(settings.codeDrops());
                        case "trophy" -> settings.trophy().orElse("none");
                        case "milestones" ->
                                settings.milestones().stream()
                                        .map(m ->
                                                m.name()
                                                        + " at "
                                                        + m.kills()
                                                        + " ("
                                                        + m.discount()
                                                        + "% off)")
                                        .toList()
                                        .toString();
                        default -> settings.portraitScale().map(String::valueOf).orElse("fitted");
                    };
            String layer = from.name().toLowerCase(Locale.ROOT).replace('_', ' ');
            // the price stays a component, so that the reader's game names its coins
            Component shown =
                    name.equals("price") && price > 0
                            ? CoinLabelsFormatter.readable(price)
                            : Component.literal(value);
            Component line =
                    Component.literal("  " + name + ": ").append(shown).append(" (" + layer + ")");
            source.sendSuccess(() -> line, false);
        });
        return 1;
    }

    /** Answers the sender only. */
    private static void say(CommandSourceStack source, String text) {
        source.sendSuccess(() -> Component.literal(text), false);
    }
}
