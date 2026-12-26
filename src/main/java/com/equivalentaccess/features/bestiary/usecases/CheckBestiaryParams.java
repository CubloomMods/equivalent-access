package com.equivalentaccess.features.bestiary.usecases;

import com.equivalentaccess.features.bestiary.domain.ConfigReport;
import java.util.List;
import java.util.function.Predicate;

/**
 * What a check looks at.
 *
 * @param reports what each file holds
 * @param creature whether the game has a creature of an id
 * @param item whether the game has an item of an id
 */
public record CheckBestiaryParams(
        List<ConfigReport> reports, Predicate<String> creature, Predicate<String> item) {
    /** Keeps its own copy of the reports. */
    public CheckBestiaryParams {
        reports = List.copyOf(reports);
    }
}
