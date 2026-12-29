package com.equivalentaccess.features.economy.domain.usecases;

import java.util.List;

/**
 * One mod to report on.
 *
 * @param mod the mod's id
 * @param items every item id the mod has
 */
public record ReportValuesParams(String mod, List<String> items) {
    /** Keeps its own copy. */
    public ReportValuesParams {
        items = List.copyOf(items);
    }
}
