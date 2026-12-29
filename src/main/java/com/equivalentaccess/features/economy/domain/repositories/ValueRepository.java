package com.equivalentaccess.features.economy.domain.repositories;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import java.util.Map;
import java.util.Optional;

/** Where item values come from. */
public interface ValueRepository {
    /** Item id to value, each above nothing. */
    Map<String, AmountEntity> all();

    /** What a sale of each item that is not simply itself teaches, empty for nothing. */
    default Map<String, Optional<String>> learns() {
        return Map.of();
    }
}
