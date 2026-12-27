package com.equivalentaccess.features.estate.domain.repositories;

import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import java.util.List;
import java.util.Optional;

/** The holdings the pack defines. */
public interface HoldingRepository {
    /** Every holding, in the order the pack lists them. */
    List<HoldingEntity> all();

    /** The holding with this id. */
    default Optional<HoldingEntity> find(String id) {
        return all().stream().filter(g -> g.id().equals(id)).findFirst();
    }
}
