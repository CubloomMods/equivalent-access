package com.equivalentaccess.features.surveyor.client.calculators;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.client.entities.CompassLineEntity;
import com.equivalentaccess.features.surveyor.client.states.CompassPageState;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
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
        Set<String> folded = state.folded();
        List<CompassLineEntity> out = new ArrayList<>();
        groups.forEach((category, places) -> {
            if (places.isEmpty()) return;
            boolean closed = query.isEmpty() && folded.contains(category);
            out.add(CompassLineEntity.heading(category, places.size(), closed));
            if (!closed) places.forEach(row -> out.add(CompassLineEntity.sign(row)));
        });
        return out;
    }

    /** Every dimension some place is in, in the order first met. */
    public static List<String> dimensions(List<CompassRowEntity> rows) {
        return rows.stream()
                .flatMap(row -> row.dimensions().stream())
                .distinct()
                .collect(Collectors.toList());
    }

    /** Every mod some place is of, in the order first met. */
    public static List<String> mods(List<CompassRowEntity> rows) {
        return rows.stream().map(CompassRowEntity::mod).distinct().collect(Collectors.toList());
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
        if (state.yours()) return row.standing() != Enums.CompassStanding.FOR_SALE;
        return state.dimension().map(row.dimensions()::contains).orElse(true)
                && state.mod().map(row.mod()::equals).orElse(true);
    }

    /** Whether the search words find a place. */
    private static boolean matches(
            CompassRowEntity row, String query, Function<CompassRowEntity, String> names) {
        if (query.startsWith("@")) return row.mod().contains(query.substring(1));
        return names.apply(row).toLowerCase(Locale.ROOT).contains(query);
    }
}
