package com.equivalentaccess.features.codex.domain;

import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.function.Function;

/** The part of a list a grid shows: searching, scrolling and which cell a point is in. */
public final class CatalogView {
    private CatalogView() {}

    /** The entries whose name holds the query, ignoring case; all of them for a blank query. */
    public static <T> List<T> search(List<T> entries, Function<T, String> name, String query) {
        String wanted = query.strip().toLowerCase(Locale.ROOT);
        if (wanted.isEmpty()) return List.copyOf(entries);
        return entries.stream()
                .filter(e -> name.apply(e).toLowerCase(Locale.ROOT).contains(wanted))
                .toList();
    }

    /** The first row kept inside what can be scrolled to. */
    public static int clampRow(int row, int entries, int columns, int rows) {
        int last = Math.max(0, (entries + columns - 1) / columns - rows);
        return Math.max(0, Math.min(row, last));
    }

    /**
     * The entry under a point given from the grid's corner, or empty outside the grid and past the
     * last entry.
     */
    public static OptionalInt entryAt(
            int x, int y, int cell, int columns, int rows, int firstRow, int entries) {
        if (x < 0 || y < 0 || x >= columns * cell || y >= rows * cell) return OptionalInt.empty();
        int index = (firstRow + y / cell) * columns + x / cell;
        return index < entries ? OptionalInt.of(index) : OptionalInt.empty();
    }
}
