package com.equivalentaccess.features.economy.domain.entities;

import com.equivalentaccess.features.economy.domain.repositories.ValueRepository;
import java.util.Map;
import java.util.Optional;

/** Values as they were handed over, such as those a server sent to a client. */
public record FixedValuesEntity(Map<String, AmountEntity> all, Map<String, Optional<String>> learns)
        implements ValueRepository {
    /** Keeps its own copies. */
    public FixedValuesEntity {
        all = Map.copyOf(all);
        learns = Map.copyOf(learns);
    }
}
