package com.equivalentaccess.features.bestiary.game.commands;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureSettingsEntity;
import com.equivalentaccess.features.bestiary.domain.repositories.BestiaryRepository;
import com.equivalentaccess.features.bestiary.domain.usecases.CheckBestiaryParams;
import com.equivalentaccess.features.bestiary.domain.usecases.CheckBestiaryUseCase;
import com.equivalentaccess.features.bestiary.game.services.CreatureCatalogService;
import com.equivalentaccess.features.bestiary.game.services.SigilOffersService;
import com.equivalentaccess.features.codex.game.services.IconsService;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.google.gson.Gson;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.ToIntBiFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** {@code /equivalentaccess bestiary edit|info|check}, for pack makers. */
public final class BestiaryCommand {
    /** Writes a setting's value as a file would. */
    private static final Gson GSON = new Gson();

    /** The settings the commands show and create. */
    private final BestiaryRepository repository;

    /** Each creature's price. */
    private final SigilOffersService offers;

    /** Finds what is wrong with the files. */
    private final CheckBestiaryUseCase check = new CheckBestiaryUseCase();

    /** Commands over these settings and prices. */
    public BestiaryCommand(BestiaryRepository repository, SigilOffersService offers) {
        this.repository = repository;
        this.offers = offers;
    }

    /** Adds the subcommands, for operators. */
    public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("equivalentaccess")
                        .requires(s -> s.hasPermission(2))
                        .then(
                                Commands.literal("bestiary")
                                        .then(onCreature("edit", this::edit))
                                        .then(onCreature("info", this::info))
                                        .then(
                                                Commands.literal("check")
                                                        .executes(c -> check(c.getSource())))));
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
                                    if (!CreatureCatalogService.has(creature)) {
                                        c.getSource()
                                                .sendFailure(
                                                        Component.literal(
                                                                "No creature is called "
                                                                        + creature));
                                        return 0;
                                    }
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
                        case "profitPercent" -> Integer.toString(settings.profitPercent());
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

    /** Lists what is wrong with the files; returns how many problems. */
    private int check(CommandSourceStack source) {
        List<String> problems =
                check.execute(
                        new CheckBestiaryParams(
                                repository.reports(),
                                CreatureCatalogService::has,
                                item -> IconsService.of(item).isPresent()));
        if (problems.isEmpty()) {
            say(source, "Bestiary: no problems found.");
        } else {
            problems.forEach(line -> source.sendFailure(Component.literal(line)));
        }
        return problems.size();
    }

    /** Answers the sender only. */
    private static void say(CommandSourceStack source, String text) {
        source.sendSuccess(() -> Component.literal(text), false);
    }
}
