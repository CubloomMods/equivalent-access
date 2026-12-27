package com.equivalentaccess.features.surveyor.domain.entities;

import java.util.List;

/**
 * A place another mod's command finds. The command leaves its answer in a command storage, which is
 * only read. No dimensions means any.
 */
public record CommandFinderEntity(String command, String storage, List<String> dimensions) {
    /** Keeps its own copy of the dimensions. */
    public CommandFinderEntity {
        dimensions = List.copyOf(dimensions);
    }
}
