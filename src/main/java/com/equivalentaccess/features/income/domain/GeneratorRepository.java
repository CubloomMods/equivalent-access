package com.equivalentaccess.features.income.domain;

import java.util.List;
import java.util.Optional;

/** The generators the pack defines. */
public interface GeneratorRepository {
    /** Every generator, in the order the pack lists them. */
    List<Generator> all();

    /** The generator with this id. */
    default Optional<Generator> find(String id) {
        return all().stream().filter(g -> g.id().equals(id)).findFirst();
    }
}
