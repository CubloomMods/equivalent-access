package com.equivalentaccess.features.surveyor.game.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.game.states.CodexSessionState;
import com.equivalentaccess.features.surveyor.game.payloads.CompassActionPayload;
import com.equivalentaccess.features.surveyor.game.payloads.CompassRequestPayload;
import com.equivalentaccess.features.surveyor.game.services.CompassDeskService;
import com.equivalentaccess.shared.platform.handlers.GameThreadHandler;
import com.equivalentaccess.shared.throttles.RequestThrottle;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** What a player's Compasses tab asks of the server; only an open Codex is answered. */
public final class CompassMessagesHandler {
    /** Answers about compasses. */
    private final Supplier<CompassDeskService> desk;

    /** Keeps a client's requests from being answered too often. */
    private final RequestThrottle requests = new RequestThrottle(Constants.Compass.REQUEST_TICKS);

    /** Keeps actions, which each answer with the whole state, apart in time. */
    private final RequestThrottle actions = new RequestThrottle(Constants.Compass.ACTION_TICKS);

    /** Answers and acts through {@code desk}, asked for once the items are registered. */
    public CompassMessagesHandler(Supplier<CompassDeskService> desk) {
        this.desk = desk;
    }

    /** Registers what a client says to the server. */
    public void register(PayloadRegistrar registrar) {
        registrar.playToServer(
                CompassRequestPayload.TYPE,
                CompassRequestPayload.CODEC,
                (payload, context) ->
                        GameThreadHandler.run(
                                context,
                                () -> {
                                    if (context.player() instanceof ServerPlayer player
                                            && CodexSessionState.isOpenFor(player)
                                            && requests.allows(
                                                    player.getUUID(),
                                                    player.server.getTickCount())) {
                                        desk.get().sendState(player);
                                    }
                                }));
        registrar.playToServer(
                CompassActionPayload.TYPE,
                CompassActionPayload.CODEC,
                (payload, context) ->
                        GameThreadHandler.run(
                                context,
                                () -> {
                                    if (context.player() instanceof ServerPlayer player
                                            && CodexSessionState.isOpenFor(player)
                                            && actions.allows(
                                                    player.getUUID(),
                                                    player.server.getTickCount())) {
                                        desk.get().act(player, payload.place(), payload.action());
                                    }
                                }));
    }

    /** Forgets a player who left. */
    public void forget(UUID player) {
        requests.forget(player);
        actions.forget(player);
    }
}
