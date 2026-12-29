package com.equivalentaccess.features.economy.domain.entities;

import com.equivalentaccess.features.economy.domain.repositories.ValueRepository;
import java.util.Map;

/** Values that never change, as a client gets them from its server. */
public record FixedValuesEntity(Map<String, ItemValueEntity> items) implements ValueRepository {
    /** Keeps its own copy. */
    public FixedValuesEntity {
        items = Map.copyOf(items);
    }
}
