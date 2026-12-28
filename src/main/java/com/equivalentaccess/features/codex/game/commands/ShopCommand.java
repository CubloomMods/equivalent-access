package com.equivalentaccess.features.codex.game.commands;

import com.equivalentaccess.features.codex.data.parsers.ItemStackParser;
import com.equivalentaccess.features.codex.domain.entities.ShopEntity;
import com.equivalentaccess.features.codex.domain.repositories.ShopRepository;
import com.equivalentaccess.features.codex.domain.usecases.CheckShopParams;
import com.equivalentaccess.features.codex.domain.usecases.CheckShopResult;
import com.equivalentaccess.features.codex.domain.usecases.CheckShopUseCase;
import com.equivalentaccess.features.codex.game.gateways.GameShopInspectorGateway;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.List;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

/** {@code /equivalentaccess shop check <shop>}, for pack makers. */
public final class ShopCommand {
    /** The pack's shops. */
    private final ShopRepository shops;

    /** Finds what is wrong with a shop. */
    private final CheckShopUseCase check;

    /** Parses the stacks entries name. */
    private final ItemStackParser stacks;

    /** Checks shops of {@code shops}. */
    public ShopCommand(ShopRepository shops, CheckShopUseCase check, ItemStackParser stacks) {
        this.shops = shops;
        this.check = check;
        this.stacks = stacks;
    }

    /** Adds the shop check subcommand. */
    public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("equivalentaccess")
                        .requires(s -> s.hasPermission(2))
                        .then(
                                Commands.literal("shop")
                                        .then(
                                                Commands.literal("check")
                                                        .then(
                                                                Commands.argument(
                                                                                "shop",
                                                                                StringArgumentType
                                                                                        .word())
                                                                        .suggests((c, b) ->
                                                                                SharedSuggestionProvider
                                                                                        .suggest(
                                                                                                shops
                                                                                                        .all()
                                                                                                        .stream()
                                                                                                        .map(
                                                                                                                ShopEntity
                                                                                                                        ::id),
                                                                                                b))
                                                                        .executes(c ->
                                                                                run(
                                                                                        c
                                                                                                .getSource(),
                                                                                        StringArgumentType
                                                                                                .getString(
                                                                                                        c,
                                                                                                        "shop")))))));
    }

    /** Checks one shop and lists its problems. */
    private int run(CommandSourceStack source, String shopId) {
        Optional<CheckShopResult> found =
                check.execute(
                        new CheckShopParams(shopId, new GameShopInspectorGateway(source, stacks)));
        if (found.isEmpty()) {
            source.sendFailure(
                    Component.translatable("command.equivalent_access.unknown_shop", shopId));
            return 0;
        }
        List<String> problems = found.get().problems();
        int total = found.get().total();
        if (problems.isEmpty()) {
            source.sendSuccess(
                    () ->
                            Component.literal(
                                    "Shop '" + shopId + "': all " + total + " entries resolve."),
                    false);
        } else {
            source.sendFailure(
                    Component.literal(
                            "Shop '"
                                    + shopId
                                    + "': "
                                    + problems.size()
                                    + " of "
                                    + total
                                    + " entries do not resolve: "
                                    + problems));
        }
        return total - problems.size();
    }
}
