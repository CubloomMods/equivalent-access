package com.equivalentaccess.features.economy.domain.entities;

import java.util.Map;
import java.util.Optional;

/**
 * The items that stand for another one.
 *
 * @param copies by item id, the item whose value it takes
 * @param taught by item id, what its sale teaches where that is not itself, empty for nothing
 */
public record StandInsEntity(Map<String, String> copies, Map<String, Optional<String>> taught) {
    /** Keeps its own copies. */
    public StandInsEntity {
        copies = Map.copyOf(copies);
        taught = Map.copyOf(taught);
    }
}
