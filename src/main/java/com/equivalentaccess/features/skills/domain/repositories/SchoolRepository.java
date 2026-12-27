package com.equivalentaccess.features.skills.domain.repositories;

import com.equivalentaccess.features.skills.domain.entities.SchoolEntity;
import java.util.List;
import java.util.Optional;

/** The schools the pack defines. */
public interface SchoolRepository {
    /** Every school, in the order the wheel shows them. */
    List<SchoolEntity> all();

    /** The school with this id. */
    default Optional<SchoolEntity> find(String id) {
        return all().stream().filter(s -> s.id().equals(id)).findFirst();
    }
}
