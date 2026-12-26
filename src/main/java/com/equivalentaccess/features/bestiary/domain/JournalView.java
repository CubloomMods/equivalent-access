package com.equivalentaccess.features.bestiary.domain;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.domain.calculators.CatalogViewCalculator;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/** Which lines the contents page shows, and in what order. */
public final class JournalView {
    /** Holds functions only: never made. */
    private JournalView() {}

    /**
     * The known creatures the filter and the query leave: pinned ones first, then by name, except
     * that those close to unlocking are ordered by how close. The query works as on the collection
     * page, {@code @} for a mod.
     */
    public static List<JournalRow> rows(
            List<JournalRow> known,
            Function<JournalRow, String> name,
            String query,
            Enums.JournalFilter filter) {
        List<JournalRow> matching =
                CatalogViewCalculator.search(known, name, JournalRow::id, query).stream()
                        .filter(row ->
                                switch (filter) {
                                    case ALL -> true;
                                    case SEALED -> row.sealed();
                                    case CLOSE ->
                                            row.sigil()
                                                    && !row.sealed()
                                                    && row.progress().defeated() > 0;
                                })
                        .toList();
        Comparator<JournalRow> byName = Comparator.comparing(name);
        Comparator<JournalRow> order =
                filter == Enums.JournalFilter.CLOSE
                        ? Comparator.comparingDouble(JournalRow::share)
                                .reversed()
                                .thenComparing(byName)
                        : byName;
        Comparator<JournalRow> pinned = Comparator.comparing(row -> !row.favourite());
        return matching.stream().sorted(pinned.thenComparing(order)).toList();
    }
}
