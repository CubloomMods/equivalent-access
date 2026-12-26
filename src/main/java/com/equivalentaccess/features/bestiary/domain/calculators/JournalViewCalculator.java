package com.equivalentaccess.features.bestiary.domain.calculators;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.domain.entities.JournalRowEntity;
import com.equivalentaccess.features.codex.domain.calculators.CatalogViewCalculator;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/** Which lines the contents page shows, and in what order. */
public final class JournalViewCalculator {
    /** Holds functions only: never made. */
    private JournalViewCalculator() {}

    /**
     * The known creatures the filter and the query leave: pinned ones first, then by name, except
     * that those close to unlocking are ordered by how close. The query works as on the collection
     * page, {@code @} for a mod.
     */
    public static List<JournalRowEntity> rows(
            List<JournalRowEntity> known,
            Function<JournalRowEntity, String> name,
            String query,
            Enums.JournalFilter filter) {
        List<JournalRowEntity> matching =
                CatalogViewCalculator.search(known, name, JournalRowEntity::id, query).stream()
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
        Comparator<JournalRowEntity> byName = Comparator.comparing(name);
        Comparator<JournalRowEntity> order =
                filter == Enums.JournalFilter.CLOSE
                        ? Comparator.comparingDouble(JournalRowEntity::share)
                                .reversed()
                                .thenComparing(byName)
                        : byName;
        Comparator<JournalRowEntity> pinned = Comparator.comparing(row -> !row.favourite());
        return matching.stream().sorted(pinned.thenComparing(order)).toList();
    }
}
