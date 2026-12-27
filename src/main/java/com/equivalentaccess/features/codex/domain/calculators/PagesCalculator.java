package com.equivalentaccess.features.codex.domain.calculators;

import java.util.List;

/** Splits the rows of a Codex tab into pages. */
public final class PagesCalculator {
    /** Holds functions only: never made. */
    private PagesCalculator() {}

    /** How many pages the rows fill; an empty list still has one. */
    public static int count(int rows, int perPage) {
        return Math.max(1, (rows + perPage - 1) / perPage);
    }

    /** The page number kept inside the pages there are. */
    public static int clamp(int page, int rows, int perPage) {
        return Math.max(0, Math.min(count(rows, perPage) - 1, page));
    }

    /** The rows of one page. */
    public static <T> List<T> visible(List<T> rows, int page, int perPage) {
        int from = Math.min(rows.size(), page * perPage);
        return rows.subList(from, Math.min(rows.size(), from + perPage));
    }
}
