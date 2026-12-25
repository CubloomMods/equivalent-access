package com.equivalentaccess.features.value.domain;

import com.equivalentaccess.shared.money.Copper;
import java.util.Map;

/** Values as they were handed over, such as those a server sent to a client. */
public record FixedValues(Map<String, Copper> all, Map<String, String> sellsAs)
        implements ValueRepository {
    /** Keeps its own copies. */
    public FixedValues {
        all = Map.copyOf(all);
        sellsAs = Map.copyOf(sellsAs);
    }
}
