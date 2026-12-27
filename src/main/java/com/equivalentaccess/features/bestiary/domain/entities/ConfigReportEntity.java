package com.equivalentaccess.features.bestiary.domain.entities;

import java.util.List;
import java.util.Optional;

/**
 * What one config file holds that a pack maker should know.
 *
 * @param file the file, as a path below the config folder
 * @param entityId the creature it is for, when it is a creature file
 * @param problems what could not be used
 * @param items every item id the file names
 */
public record ConfigReportEntity(
        String file, Optional<String> entityId, List<String> problems, List<String> items) {
    /** Keeps its own copies of the lists. */
    public ConfigReportEntity {
        problems = List.copyOf(problems);
        items = List.copyOf(items);
    }
}
