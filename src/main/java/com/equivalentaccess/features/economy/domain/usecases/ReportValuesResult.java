package com.equivalentaccess.features.economy.domain.usecases;

import java.util.List;
import java.util.Optional;

/**
 * What a report found.
 *
 * @param priced how many items have a value of their own
 * @param variants how many have no value of their own but rules that price variants
 * @param removed how many the pack set to 0
 * @param missing items without a value that the pack did not set to 0, in name order
 * @param file where the whole list is, empty when it could not be written
 */
public record ReportValuesResult(
        int priced, int variants, int removed, List<String> missing, Optional<String> file) {
    /** Keeps its own copy. */
    public ReportValuesResult {
        missing = List.copyOf(missing);
    }
}
