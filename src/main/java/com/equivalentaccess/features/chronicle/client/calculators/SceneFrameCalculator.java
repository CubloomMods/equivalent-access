package com.equivalentaccess.features.chronicle.client.calculators;

import com.equivalentaccess.features.chronicle.client.states.FrameState;
import java.util.List;

/** Which frame of a moving picture shows after some time, going round and round. */
public final class SceneFrameCalculator {
    /** Holds functions only: never made. */
    private SceneFrameCalculator() {}

    /** The frame {@code ticks} after the start; the first of the sheet for a still picture. */
    public static int at(List<FrameState> steps, long ticks) {
        long round = steps.stream().mapToLong(FrameState::ticks).sum();
        if (round <= 0) return 0;
        long left = Math.floorMod(ticks, round);
        for (FrameState step : steps) {
            if (left < step.ticks()) return step.index();
            left -= step.ticks();
        }
        return 0;
    }
}
