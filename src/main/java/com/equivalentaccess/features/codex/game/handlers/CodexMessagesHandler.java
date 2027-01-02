package com.equivalentaccess.features.codex.game.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.game.menus.CodexMenu;
import com.equivalentaccess.features.codex.game.payloads.BuyPayload;
import com.equivalentaccess.features.codex.game.payloads.ConfirmAnswerPayload;
import com.equivalentaccess.features.codex.game.payloads.GridClickPayload;
import com.equivalentaccess.features.codex.game.payloads.OpenCodexPayload;
import com.equivalentaccess.features.codex.game.payloads.ShopBuyPayload;
import com.equivalentaccess.features.codex.game.payloads.ShopRequestPayload;
import com.equivalentaccess.features.codex.game.payloads.ToggleFavouritePayload;
import com.equivalentaccess.features.codex.game.payloads.ToggleLockPayload;
import com.equivalentaccess.features.codex.game.services.CodexOpeningService;
import com.equivalentaccess.features.codex.game.services.CodexTradingService;
import com.equivalentaccess.features.codex.game.services.ShopService;
import com.equivalentaccess.features.codex.game.states.CodexSessionState;
import com.equivalentaccess.shared.platform.handlers.GameThreadHandler;
import com.equivalentaccess.shared.throttles.RequestThrottle;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** What a player's Codex asks of the server; all but the key need the Codex open. */
public final class CodexMessagesHandler {
    /** Opens the Codex. */
    private final CodexOpeningService opening;

    /** Sells, buys and marks for a player. */
    private final CodexTradingService trading;

    /** Shows shops and sells from them. */
    private final ShopService shopService;

    /** Keeps a client's shop requests from being answered too often. */
    private final RequestThrottle shopRequests = new RequestThrottle(Constants.Shop.REQUEST_TICKS);

    /** Opens through {@code opening}, trades through {@code trading} and {@code shopService}. */
    public CodexMessagesHandler(
            CodexOpeningService opening, CodexTradingService trading, ShopService shopService) {
        this.opening = opening;
        this.trading = trading;
        this.shopService = shopService;
    }

    /** Registers what a client says to the server. */
    public void register(PayloadRegistrar registrar) {
        registrar.playToServer(
                OpenCodexPayload.TYPE,
                OpenCodexPayload.CODEC,
                (p, ctx) -> GameThreadHandler.run(ctx, () -> opening.byKey(ctx.player())));
        registrar.playToServer(
                BuyPayload.TYPE,
                BuyPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () ->
                                        inMenu(
                                                ctx.player(),
                                                p.containerId(),
                                                (player, menu) ->
                                                        trading.buy(
                                                                player,
                                                                menu,
                                                                p.itemId(),
                                                                p.wholeStack()))));
        registrar.playToServer(
                GridClickPayload.TYPE,
                GridClickPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () ->
                                        inMenu(
                                                ctx.player(),
                                                p.containerId(),
                                                (player, menu) ->
                                                        trading.gridClick(
                                                                player,
                                                                menu,
                                                                p.itemId(),
                                                                p.one(),
                                                                p.wholeStack()))));
        registrar.playToServer(
                ConfirmAnswerPayload.TYPE,
                ConfirmAnswerPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () ->
                                        inMenu(
                                                ctx.player(),
                                                p.containerId(),
                                                (player, menu) ->
                                                        trading.answer(
                                                                player,
                                                                menu,
                                                                p.question(),
                                                                p.sell()))));
        registrar.playToServer(
                ToggleFavouritePayload.TYPE,
                ToggleFavouritePayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () ->
                                        inMenu(
                                                ctx.player(),
                                                p.containerId(),
                                                (player, menu) ->
                                                        trading.toggleFavourite(
                                                                player, p.itemId()))));
        registrar.playToServer(
                ToggleLockPayload.TYPE,
                ToggleLockPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () ->
                                        inMenu(
                                                ctx.player(),
                                                p.containerId(),
                                                (player, menu) ->
                                                        trading.toggleLock(
                                                                player, menu, p.slot()))));
        registrar.playToServer(
                ShopRequestPayload.TYPE,
                ShopRequestPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () -> {
                                    // answering checks every entry, so only an open Codex, not
                                    // often
                                    if (ctx.player() instanceof ServerPlayer sp
                                            && CodexSessionState.isOpenFor(sp)
                                            && shopRequests.allows(
                                                    sp.getUUID(), sp.server.getTickCount())) {
                                        shopService.sendState(sp, p.shopId());
                                    }
                                }));
        registrar.playToServer(
                ShopBuyPayload.TYPE,
                ShopBuyPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () -> {
                                    if (ctx.player() instanceof ServerPlayer sp
                                            && CodexSessionState.isOpenFor(sp)) {
                                        shopService.buy(sp, p.shopId(), p.entryId());
                                    }
                                }));
    }

    /** Forgets a player who left. */
    public void forget(UUID player) {
        shopRequests.forget(player);
    }

    /** Runs {@code work} only while the player has that very Codex menu open. */
    private static void inMenu(
            Player player, int containerId, BiConsumer<ServerPlayer, CodexMenu> work) {
        if (player instanceof ServerPlayer sp
                && sp.containerMenu instanceof CodexMenu menu
                && menu.containerId == containerId
                && menu.stillValid(sp)) {
            work.accept(sp, menu);
        }
    }
}
