package com.equivalentaccess.features.economy.value.domain;

import com.equivalentaccess.features.economy.money.domain.Copper;
import java.util.Map;

/** Where item values come from. */
public interface ValueRepository {
    /** Item id to value, each above nothing. */
    Map<String, Copper> all();

    /** For each item that trades as another one, which. */
    default Map<String, String> sellsAs() {
        return Map.of();
    }
}
