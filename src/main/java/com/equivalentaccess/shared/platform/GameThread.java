package com.equivalentaccess.shared.platform;

import com.equivalentaccess.core.constants.ModConstants;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Moves the handling of a network message onto the game thread. */
public final class GameThread {
    private GameThread() {}

    /** Runs {@code work} on the game thread; an error there is logged instead of lost. */
    public static void run(IPayloadContext context, Runnable work) {
        var unused =
                context.enqueueWork(work)
                        .exceptionally(error -> {
                            ModConstants.LOG.error("A network message failed", error);
                            return null;
                        });
    }
}
