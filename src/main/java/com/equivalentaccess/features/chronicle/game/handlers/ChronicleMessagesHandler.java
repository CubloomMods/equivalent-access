package com.equivalentaccess.features.chronicle.game.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleBuyPayload;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleCollectPayload;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleRequestPayload;
import com.equivalentaccess.features.chronicle.game.services.ChronicleService;
import com.equivalentaccess.features.codex.game.states.CodexSessionState;
import com.equivalentaccess.shared.platform.handlers.GameThreadHandler;
import com.equivalentaccess.shared.throttles.RequestThrottle;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** What a player's Chronicle tab asks of the server; only an open Codex is answered. */
public final class ChronicleMessagesHandler {
    /** Lists and sells stories. */
    private final ChronicleService service;

    /** Whether the world has the feature on. */
    private final BooleanSupplier on;

    /** Keeps a client's requests from being answered too often. */
    private final RequestThrottle requests = new RequestThrottle(Constants.Income.REQUEST_TICKS);

    /** Keeps actions, which each answer with the whole state, apart in time. */
    private final RequestThrottle actions = new RequestThrottle(Constants.Income.ACTION_TICKS);

    /** Answers, buys and collects through {@code service}. */
    public ChronicleMessagesHandler(ChronicleService service, BooleanSupplier on) {
        this.service = service;
        this.on = on;
    }

    /** Registers what a client says to the server. */
    public void register(PayloadRegistrar registrar) {
        registrar.playToServer(
                ChronicleRequestPayload.TYPE,
                ChronicleRequestPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () -> {
                                    // answering walks prices, so only an open Codex, not often
                                    if (ctx.player() instanceof ServerPlayer sp
                                            && CodexSessionState.isOpenFor(sp)
                                            && requests.allows(
                                                    sp.getUUID(), sp.server.getTickCount())) {
                                        service.sendState(sp);
                                    }
                                }));
        registrar.playToServer(
                ChronicleBuyPayload.TYPE,
                ChronicleBuyPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () -> {
                                    if (on.getAsBoolean()
                                            && ctx.player() instanceof ServerPlayer sp
                                            && CodexSessionState.isOpenFor(sp)
                                            && actions.allows(
                                                    sp.getUUID(), sp.server.getTickCount())) {
                                        service.buy(sp, p.storyId(), p.amount());
                                    }
                                }));
        registrar.playToServer(
                ChronicleCollectPayload.TYPE,
                ChronicleCollectPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () -> {
                                    if (on.getAsBoolean()
                                            && ctx.player() instanceof ServerPlayer sp
                                            && CodexSessionState.isOpenFor(sp)
                                            && actions.allows(
                                                    sp.getUUID(), sp.server.getTickCount())) {
                                        service.collect(sp, p.storyId());
                                    }
                                }));
    }

    /** Forgets a player who left. */
    public void forget(UUID player) {
        requests.forget(player);
        actions.forget(player);
    }
}
