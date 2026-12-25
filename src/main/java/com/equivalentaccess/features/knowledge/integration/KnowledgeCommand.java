package com.equivalentaccess.features.knowledge.integration;

import com.equivalentaccess.features.knowledge.domain.KnowledgeSetRepository;
import com.equivalentaccess.shared.platform.ProjectEBridge;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.Collection;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

/** /equivalentaccess learn <set> [targets]: teach a knowledge set directly (op level 2). */
final class KnowledgeCommand {
    private final KnowledgeSetRepository repository;
    private final KnowledgeItems setItems;

    KnowledgeCommand(KnowledgeSetRepository repository, KnowledgeItems items) {
        this.repository = repository;
        this.setItems = items;
    }

    void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("equivalentaccess")
                        .requires(s -> s.hasPermission(2))
                        .then(
                                Commands.literal("learn")
                                        .then(
                                                Commands.argument("set", StringArgumentType.word())
                                                        .suggests((c, b) ->
                                                                net.minecraft.commands
                                                                        .SharedSuggestionProvider
                                                                        .suggest(
                                                                                repository.ids(),
                                                                                b))
                                                        .executes(c ->
                                                                learn(
                                                                        c.getSource(),
                                                                        StringArgumentType
                                                                                .getString(
                                                                                        c, "set"),
                                                                        java.util.List.of(
                                                                                c.getSource()
                                                                                        .getPlayerOrException())))
                                                        .then(
                                                                Commands.argument(
                                                                                "targets",
                                                                                EntityArgument
                                                                                        .players())
                                                                        .executes(c ->
                                                                                learn(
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

    private int learn(CommandSourceStack source, String setId, Collection<ServerPlayer> targets) {
        var items = setItems.resolve(setId);
        if (items.isEmpty()) {
            source.sendFailure(
                    Component.translatable("message.equivalent_access.unknown_set", setId));
            return 0;
        }
        int total = 0;
        for (ServerPlayer p : targets) {
            for (Item item : items.get()) if (ProjectEBridge.learn(p, item)) total++;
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
