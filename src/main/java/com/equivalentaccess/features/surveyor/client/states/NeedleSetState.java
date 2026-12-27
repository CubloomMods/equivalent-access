package com.equivalentaccess.features.surveyor.client.states;

import com.equivalentaccess.core.constants.Constants;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/** The needles being drawn, so that each keeps its swing; the longest unused are forgotten. */
public final class NeedleSetState {
    /** The needles by who shows which place, the longest unused first. */
    private final Map<String, NeedleState> needles = new LinkedHashMap<>(16, 0.75f, true);

    /** The needle of this key, a new one at rest when it was not remembered. */
    public NeedleState of(String key) {
        NeedleState needle =
                needles.computeIfAbsent(
                        key,
                        unused -> new NeedleState(Constants.Compass.REST_DEGREES, new Random()));
        if (needles.size() > Constants.Compass.NEEDLES_KEPT) {
            needles.remove(needles.keySet().iterator().next());
        }
        return needle;
    }
}
