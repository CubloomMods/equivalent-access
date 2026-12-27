package com.equivalentaccess.features.codex.domain.calculators;

/** How many more of an item fit. */
public final class RoomCalculator {
    /** Holds functions only: never made. */
    private RoomCalculator() {}

    /**
     * On the cursor: a whole stack when it is empty, the rest of the stack when it holds the same
     * item, nothing when it holds another.
     */
    public static int onCursor(boolean empty, boolean sameItem, int held, int stackSize) {
        if (empty) return stackSize;
        return sameItem ? Math.max(0, stackSize - held) : 0;
    }
}
