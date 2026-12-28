package com.equivalentaccess.features.surveyor.client.calculators;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.client.entities.CompassLineEntity;
import com.equivalentaccess.features.surveyor.client.states.CompassPageState;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/** Works out what the compass page lists for what the player chose. */
public final class CompassViewCalculator {
    /** No instances: only static members. */
    private CompassViewCalculator() {}

    /**
     * The headings and signs to list. A search looks through every place, opens every heading and
     * matches {@code @mod} against the mod's id.
     */
    public static List<CompassLineEntity> lines(
            List<CompassRowEntity> rows,
            CompassPageState state,
            Function<CompassRowEntity, String> names) {
        String query = state.query().trim().toLowerCase(Locale.ROOT);
        Map<String, List<CompassRowEntity>> groups = new LinkedHashMap<>();
        // first, so that the heading is at the top; each favourite keeps its own heading too
        groups.put(Constants.Compass.FAVOURITES, new ArrayList<>());
        for (CompassRowEntity row : rows) {
            if (!(query.isEmpty() ? chosen(row, state) : matches(row, query, names))) continue;
            groups.computeIfAbsent(row.category(), key -> new ArrayList<>()).add(row);
            if (row.favourite()) groups.get(Constants.Compass.FAVOURITES).add(row);
        }
        List<CompassLineEntity> out = new ArrayList<>();
        groups.forEach((category, places) -> {
            if (places.isEmpty()) return;
            boolean closed = query.isEmpty() && !state.openGroup().equals(Optional.of(category));
            out.add(CompassLineEntity.heading(category, places.size(), closed));
            if (!closed) places.forEach(row -> out.add(CompassLineEntity.sign(row)));
        });
        return out;
    }

    /** The dimensions some place of the picked source is in. */
    public static List<String> dimensions(List<CompassRowEntity> rows, Optional<String> mod) {
        return rows.stream()
                .filter(row -> mod.map(row.mod()::equals).orElse(true))
                .flatMap(row -> row.dimensions().stream())
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * The line at {@code offset} pixels under the list's top, shown from line {@code scroll}. None
     * outside the {@code height} of the list, so a cut off line counts only where it shows.
     */
    public static Optional<CompassLineEntity> lineAt(
            List<CompassLineEntity> lines, int scroll, double offset, int height) {
        if (offset < 0 || offset >= height) return Optional.empty();
        int bottom = 0;
        for (CompassLineEntity line : lines.subList(Math.min(scroll, lines.size()), lines.size())) {
            bottom += heightOf(line);
            if (offset < bottom) return Optional.of(line);
        }
        return Optional.empty();
    }

    /** The places of a source and a category; an empty one of the two takes them all. */
    public static List<CompassRowEntity> of(
            List<CompassRowEntity> rows, Optional<String> mod, Optional<String> category) {
        return rows.stream()
                .filter(row -> mod.map(row.mod()::equals).orElse(true))
                .filter(row -> category.map(row.category()::equals).orElse(true))
                .toList();
    }

    /** The sources some place is from. */
    public static List<String> mods(List<CompassRowEntity> rows) {
        return rows.stream().map(CompassRowEntity::mod).distinct().collect(Collectors.toList());
    }

    /**
     * A picker's choices: the ids named in {@code first}, then the others by name. Without a search
     * the list starts with the empty choice, which picks nothing.
     */
    public static List<Optional<String>> choices(
            List<String> ids, String query, UnaryOperator<String> name, List<String> first) {
        String words = query.trim().toLowerCase(Locale.ROOT);
        Comparator<String> order =
                Comparator.<String>comparingInt(
                                id -> first.contains(id) ? first.indexOf(id) : first.size())
                        .thenComparing(name, String.CASE_INSENSITIVE_ORDER);
        List<Optional<String>> out = new ArrayList<>();
        if (words.isEmpty()) out.add(Optional.empty());
        ids.stream()
                .filter(id -> name.apply(id).toLowerCase(Locale.ROOT).contains(words))
                .sorted(order)
                .forEach(id -> out.add(Optional.of(id)));
        return out;
    }

    /** The furthest first line that still fills the list down to its last line. */
    public static int lastScroll(List<CompassLineEntity> lines, int height) {
        int used = 0;
        for (int i = lines.size() - 1; i >= 0; i--) {
            used += heightOf(lines.get(i));
            if (used > height) return i + 1;
        }
        return 0;
    }

    /** How tall a line is. */
    public static int heightOf(CompassLineEntity line) {
        return line.row().isPresent()
                ? Constants.Compass.SIGN_HEIGHT
                : Constants.Compass.HEADING_HEIGHT;
    }

    /** Whether the lit ribbons keep a place. */
    private static boolean chosen(CompassRowEntity row, CompassPageState state) {
        if (state.yours() && row.standing() == Enums.CompassStanding.FOR_SALE) return false;
        return state.dimension().map(row.dimensions()::contains).orElse(true)
                && state.mod().map(row.mod()::equals).orElse(true);
    }

    /** Whether the search words find a place. */
    private static boolean matches(
            CompassRowEntity row, String query, Function<CompassRowEntity, String> names) {
        if (query.startsWith("@")) return row.mod().contains(query.substring(1));
        return names.apply(row).toLowerCase(Locale.ROOT).contains(query);
    }

    /** How many of these places the player has bought the compass of. */
    public static int owned(List<CompassRowEntity> rows) {
        return (int)
                rows.stream()
                        .filter(row -> row.standing() != Enums.CompassStanding.FOR_SALE)
                        .count();
    }
}
