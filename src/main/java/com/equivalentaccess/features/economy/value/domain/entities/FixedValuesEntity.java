package com.equivalentaccess.features.economy.value.domain.entities;

import com.equivalentaccess.features.economy.money.domain.entities.CopperEntity;
import com.equivalentaccess.features.economy.value.domain.repositories.ValueRepository;
import java.util.Map;

/** Values as they were handed over, such as those a server sent to a client. */
public record FixedValuesEntity(Map<String, CopperEntity> all, Map<String, String> sellsAs)
        implements ValueRepository {
    /** Keeps its own copies. */
    public FixedValuesEntity {
        all = Map.copyOf(all);
        sellsAs = Map.copyOf(sellsAs);
    }
}
