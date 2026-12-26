package com.equivalentaccess.shared.platform.handlers;

import com.equivalentaccess.core.constants.Constants;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Moves the handling of a network message onto the game thread. */
public final class GameThreadHandler {
    /** Holds functions only: never made. */
    private GameThreadHandler() {}

    /** Runs {@code work} on the game thread; an error there is logged and rethrown. */
    public static void run(IPayloadContext context, Runnable work) {
        var unused =
                context.enqueueWork(work)
                        .exceptionally(error -> {
                            Constants.Mod.LOG.error("A network message failed", error);
                            throw new java.util.concurrent.CompletionException(error);
                        });
    }
}
