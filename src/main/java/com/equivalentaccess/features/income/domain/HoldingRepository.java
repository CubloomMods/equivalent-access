package com.equivalentaccess.features.income.domain;

import java.util.List;
import java.util.Optional;

/** The holdings the pack defines. */
public interface HoldingRepository {
    /** Every holding, in the order the pack lists them. */
    List<Holding> all();

    /** The holding with this id. */
    default Optional<Holding> find(String id) {
        return all().stream().filter(g -> g.id().equals(id)).findFirst();
    }
}
