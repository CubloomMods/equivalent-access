package com.equivalentaccess.features.skills.client.calculators;

import java.util.List;

/** How far the panel's rows can scroll. */
public final class PanelScrollCalculator {
    /** Holds functions only: never made. */
    private PanelScrollCalculator() {}

    /** How many of the last rows, of these heights, fit into {@code room} together. */
    public static int lastFitting(List<Integer> heights, int room) {
        int used = 0;
        int count = 0;
        for (int i = heights.size() - 1; i >= 0; i--) {
            used += heights.get(i);
            if (used > room) break;
            count++;
        }
        return count;
    }
}
