package com.equivalentaccess.features.transmutation;

/**
 * Remembers that the Codex key was pressed, so only the Transmutation screen it asked for becomes
 * the Codex. A request is good for one screen and only for a short while: if the server never opens
 * one, the next Transmutation Table or tablet still shows ProjectE's own screen. Times are in
 * milliseconds from any steadily increasing clock.
 */
final class CodexRequest {
    static final long LIFETIME_MILLIS = 5_000;

    private boolean pending;
    private long madeAt;

    void make(long now) {
        pending = true;
        madeAt = now;
    }

    /**
     * True if a request is waiting and still fresh. Either way, nothing is left waiting afterwards.
     */
    boolean take(long now) {
        boolean fresh = pending && now - madeAt <= LIFETIME_MILLIS;
        pending = false;
        return fresh;
    }
}
