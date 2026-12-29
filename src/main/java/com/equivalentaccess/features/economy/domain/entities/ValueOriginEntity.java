package com.equivalentaccess.features.economy.domain.entities;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;

/**
 * Where an item's value comes from.
 *
 * @param kind the kind of source
 * @param from the tag, the copied item or the recipe's ingredients; empty for the others
 */
public record ValueOriginEntity(Enums.ValueOrigin kind, List<String> from) {
    /** Keeps its own copy. */
    public ValueOriginEntity {
        from = List.copyOf(from);
    }
}
