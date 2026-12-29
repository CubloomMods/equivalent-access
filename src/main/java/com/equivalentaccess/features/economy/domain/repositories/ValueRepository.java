package com.equivalentaccess.features.economy.domain.repositories;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import java.util.Map;

/** Where item values come from. */
public interface ValueRepository {
    /** Item id to value, each above nothing. */
    Map<String, AmountEntity> all();

    /** For each item that trades as another one, which. */
    default Map<String, String> sellsAs() {
        return Map.of();
    }
}
