package com.equivalentaccess.features.bestiary.game.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.game.payloads.BestiaryBuyPayload;
import com.equivalentaccess.features.bestiary.game.payloads.BestiaryRequestPayload;
import com.equivalentaccess.features.bestiary.game.payloads.OpenCreaturePayload;
import com.equivalentaccess.features.bestiary.game.payloads.ToggleCreatureFavouritePayload;
import com.equivalentaccess.features.bestiary.game.services.CreaturePinService;
import com.equivalentaccess.features.bestiary.game.services.JournalFeedService;
import com.equivalentaccess.features.bestiary.game.services.SigilSaleService;
import com.equivalentaccess.features.codex.game.states.CodexSessionState;
import com.equivalentaccess.shared.platform.handlers.GameThreadHandler;
import com.equivalentaccess.shared.throttles.RequestThrottle;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** What a player's Bestiary asks of the server; only an open Codex is answered. */
public final class BestiaryMessagesHandler {
    /** Sends journals. */
    private final JournalFeedService feed;

    /** Sells sigils. */
    private final SigilSaleService sales;

    /** Pins creatures. */
    private final CreaturePinService pins;

    // each answer looks at every creature, so a player is answered only so often
    /** When each player last got the whole journal. */
    private final RequestThrottle requests = new RequestThrottle(Constants.Bestiary.REQUEST_TICKS);

    /** Answers with {@code feed}, sells through {@code sales} and pins through {@code pins}. */
    public BestiaryMessagesHandler(
            JournalFeedService feed, SigilSaleService sales, CreaturePinService pins) {
        this.feed = feed;
        this.sales = sales;
        this.pins = pins;
    }

    /** Registers what a client says to the server. */
    public void register(PayloadRegistrar registrar) {
        registrar.playToServer(
                BestiaryRequestPayload.TYPE,
                BestiaryRequestPayload.CODEC,
                (p, ctx) ->
                        whileOpen(
                                ctx,
                                player -> {
                                    if (requests.allows(
                                            player.getUUID(), player.server.getTickCount())) {
                                        feed.whole(player);
                                    }
                                }));
        registrar.playToServer(
                BestiaryBuyPayload.TYPE,
                BestiaryBuyPayload.CODEC,
                (p, ctx) -> whileOpen(ctx, player -> sales.buy(player, p.entityId(), p.count())));
        registrar.playToServer(
                OpenCreaturePayload.TYPE,
                OpenCreaturePayload.CODEC,
                (p, ctx) -> whileOpen(ctx, player -> feed.opened(player, p.entityId())));
        registrar.playToServer(
                ToggleCreatureFavouritePayload.TYPE,
                ToggleCreatureFavouritePayload.CODEC,
                (p, ctx) -> whileOpen(ctx, player -> pins.toggle(player, p.entityId())));
    }

    /** Forgets a player who left. */
    public void forget(UUID player) {
        requests.forget(player);
    }

    /** Runs {@code work} on the server's thread for a sender who has the Codex open. */
    private static void whileOpen(IPayloadContext context, Consumer<ServerPlayer> work) {
        GameThreadHandler.run(
                context,
                () -> {
                    if (context.player() instanceof ServerPlayer player
                            && CodexSessionState.isOpenFor(player)) {
                        work.accept(player);
                    }
                });
    }
}
