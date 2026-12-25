package com.equivalentaccess.features.codex.domain;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToLongFunction;

/** The part of a list a grid shows: searching, scrolling and which cell a point is in. */
public final class CatalogView {
    private CatalogView() {}

    /**
     * The entries the query names, ignoring case: all for a blank query, those of a mod for a query
     * that starts with {@code @}, and otherwise those whose name holds it.
     */
    public static <T> List<T> search(
            List<T> entries, Function<T, String> name, Function<T, String> id, String query) {
        String wanted = query.strip().toLowerCase(Locale.ROOT);
        if (wanted.isEmpty()) return List.copyOf(entries);
        boolean byMod = wanted.startsWith("@");
        String mod = byMod ? wanted.substring(1) : "";
        return entries.stream()
                .filter(e ->
                        byMod
                                ? id.apply(e).startsWith(mod)
                                        && id.apply(e).indexOf(':') >= mod.length()
                                : name.apply(e).toLowerCase(Locale.ROOT).contains(wanted))
                .toList();
    }

    /** Favourites first, and within each part the most expensive first, then by name. */
    public static <T> List<T> order(
            List<T> entries,
            Predicate<T> favourite,
            ToLongFunction<T> price,
            Function<T, String> name) {
        Comparator<T> favouritesFirst = Comparator.comparing(e -> !favourite.test(e));
        return entries.stream()
                .sorted(
                        favouritesFirst
                                .thenComparing(
                                        Comparator.<T>comparingLong(price::applyAsLong).reversed())
                                .thenComparing(name))
                .toList();
    }

    /** How many of an item at {@code price} the balance pays for. */
    public static long affordable(long balance, long price) {
        return price <= 0 ? 0 : Math.max(0, balance) / price;
    }

    /** The rows to draw: as many as the entries fill, never more than the grid shows. */
    public static int shownRows(int entries, int columns, int rows) {
        return Math.min(rows, (entries + columns - 1) / columns);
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
