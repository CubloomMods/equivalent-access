package com.equivalentaccess.features.shop.integration;

import com.equivalentaccess.features.shop.data.ShopCatalog;
import com.equivalentaccess.features.shop.domain.Shop;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * /equivalentaccess shop check <shop>: tells a pack maker which entries of a shop file do not
 * resolve to a real item.
 */
final class ShopCommand {
    void register(CommandDispatcher<CommandSourceStack> dispatcher) {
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
                                                                                net.minecraft
                                                                                        .commands
                                                                                        .SharedSuggestionProvider
                                                                                        .suggest(
                                                                                                ShopCatalog
                                                                                                        .all()
                                                                                                        .stream()
                                                                                                        .map(
                                                                                                                Shop
                                                                                                                        ::id),
                                                                                                b))
                                                                        .executes(c ->
                                                                                check(
                                                                                        c
                                                                                                .getSource(),
                                                                                        StringArgumentType
                                                                                                .getString(
                                                                                                        c,
                                                                                                        "shop")))))));
    }

    private int check(CommandSourceStack source, String shopId) {
        Shop shop = ShopCatalog.find(shopId).orElse(null);
        if (shop == null) {
            source.sendFailure(Component.literal("Unknown shop '" + shopId + "'"));
            return 0;
        }
        List<String> bad = ShopService.check(source, shop);
        int total = shop.entries().size();
        if (bad.isEmpty()) {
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
                                    + bad.size()
                                    + " of "
                                    + total
                                    + " entries do not resolve: "
                                    + bad));
        }
        return total - bad.size();
    }
}
