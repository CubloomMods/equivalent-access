package com.equivalentaccess.features.economy.domain.repositories;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOriginEntity;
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

    /** The source of every value and removal; a recipe's ingredients are not filled in. */
    default Map<String, ValueOriginEntity> origins() {
        return Map.of();
    }

    /** Where the item's value comes from; empty for one that has none and was not removed. */
    default Optional<ValueOriginEntity> origin(String itemId) {
        return Optional.empty();
    }
}
