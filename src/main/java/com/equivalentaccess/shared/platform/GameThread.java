package com.equivalentaccess.shared.platform;

import com.equivalentaccess.core.constants.ModConstants;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Moves the handling of a network message onto the game thread. */
public final class GameThread {
    /** Holds functions only: never made. */
    private GameThread() {}

    /** Runs {@code work} on the game thread; an error there is logged and rethrown. */
    public static void run(IPayloadContext context, Runnable work) {
        var unused =
                context.enqueueWork(work)
                        .exceptionally(error -> {
                            ModConstants.LOG.error("A network message failed", error);
                            throw new java.util.concurrent.CompletionException(error);
                        });
    }
}
