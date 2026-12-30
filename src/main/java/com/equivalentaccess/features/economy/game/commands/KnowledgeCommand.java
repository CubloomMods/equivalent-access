package com.equivalentaccess.features.economy.game.commands;

import com.equivalentaccess.features.economy.domain.repositories.KnowledgeSetRepository;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import com.equivalentaccess.features.economy.domain.usecases.LearnKnowledgeSetParams;
import com.equivalentaccess.features.economy.domain.usecases.LearnKnowledgeSetUseCase;
import com.equivalentaccess.features.economy.game.gateways.PlayerLearnerGateway;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import com.equivalentaccess.shared.platform.commands.RootCommand;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.Collection;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** {@code /equivalentaccess learn <set> [targets]}: teaches a knowledge set (op level 2). */
public final class KnowledgeCommand {
    /** The pack's knowledge sets. */
    private final KnowledgeSetRepository sets;

    /** Teaches a set. */
    private final LearnKnowledgeSetUseCase learn;

    /** The players' accounts. */
    private final AccountsService accounts;

    /** Which items have a value. */
    private final PriceListService prices;

    /** Teaches sets of {@code sets} through {@code learn}. */
    public KnowledgeCommand(
            KnowledgeSetRepository sets,
            LearnKnowledgeSetUseCase learn,
            AccountsService accounts,
            PriceListService prices) {
        this.sets = sets;
        this.learn = learn;
        this.accounts = accounts;
        this.prices = prices;
    }

    /** Adds the learn subcommand. */
    public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                RootCommand.literal()
                        .then(
                                Commands.literal("learn")
                                        .requires(RootCommand::isOperator)
                                        .then(
                                                Commands.argument("set", StringArgumentType.word())
                                                        .suggests((c, b) ->
                                                                SharedSuggestionProvider.suggest(
                                                                        sets.ids(), b))
                                                        .executes(c ->
                                                                run(
                                                                        c.getSource(),
                                                                        StringArgumentType
                                                                                .getString(
                                                                                        c, "set"),
                                                                        List.of(
                                                                                c.getSource()
                                                                                        .getPlayerOrException())))
                                                        .then(
                                                                Commands.argument(
                                                                                "targets",
                                                                                EntityArgument
                                                                                        .players())
                                                                        .executes(c ->
                                                                                run(
                                                                                        c
                                                                                                .getSource(),
                                                                                        StringArgumentType
                                                                                                .getString(
                                                                                                        c,
                                                                                                        "set"),
                                                                                        EntityArgument
                                                                                                .getPlayers(
                                                                                                        c,
                                                                                                        "targets")))))));
    }

    /** Teaches a set to each target and says how it went. */
    private int run(CommandSourceStack source, String setId, Collection<ServerPlayer> targets) {
        if (sets.entries(setId).isEmpty()) {
            source.sendFailure(
                    Component.translatable("message.equivalent_access.unknown_set", setId));
            return 0;
        }
        int total = 0;
        for (ServerPlayer player : targets) {
            total +=
                    learn.execute(
                                    new LearnKnowledgeSetParams(
                                            setId,
                                            new PlayerLearnerGateway(accounts, prices, player)))
                            .orElse(0);
        }
        int shown = total;
        source.sendSuccess(
                () ->
                        Component.translatable(
                                "message.equivalent_access.command_learned", shown, targets.size()),
                true);
        return total;
    }
}
