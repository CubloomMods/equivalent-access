package com.equivalentaccess.features.surveyor.client.states;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.client.calculators.CompassViewCalculator;
import com.equivalentaccess.features.surveyor.client.entities.CompassLineEntity;
import com.equivalentaccess.features.surveyor.domain.calculators.MetalCalculator;
import com.equivalentaccess.features.surveyor.domain.entities.CompassMetalsEntity;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import com.equivalentaccess.features.surveyor.domain.entities.MetalStandingEntity;
import com.equivalentaccess.shared.caches.BoundedCache;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * What the compass page works out from its rows, kept until the rows or the player's choices
 * change, as the page is drawn every frame.
 */
public final class CompassViewState {
    /** The rows everything kept here was worked out from. */
    private List<CompassRowEntity> seen = List.of();

    /** The list's lines, for the last choices. */
    private BoundedCache<List<Object>, List<CompassLineEntity>> lines = new BoundedCache<>(1);

    /** The coin of each source and category asked about. */
    private BoundedCache<List<Object>, MetalStandingEntity> standings =
            new BoundedCache<>(Constants.Compass.STANDINGS_KEPT);

    /** What the open picker offers, for the last choices. */
    private BoundedCache<List<Object>, List<Optional<String>>> choices = new BoundedCache<>(1);

    /** The headings and signs for what the player chose. */
    public List<CompassLineEntity> lines(
            List<CompassRowEntity> rows,
            CompassPageState state,
            Function<CompassRowEntity, String> names) {
        follow(rows);
        List<Object> key =
                List.of(
                        state.query(),
                        state.openGroup(),
                        state.dimension(),
                        state.mod(),
                        state.yours());
        return lines.get(key, unused -> CompassViewCalculator.lines(rows, state, names));
    }

    /** The coin of a source's places, or of one category of them. */
    public MetalStandingEntity standing(
            List<CompassRowEntity> rows,
            CompassMetalsEntity metals,
            Optional<String> source,
            Optional<String> category) {
        follow(rows);
        return standings.get(
                List.of(metals, source, category),
                unused ->
                        MetalCalculator.standing(
                                CompassViewCalculator.of(rows, source, category), metals));
    }

    /** A picker's choices, computed again for other words or another source. */
    public List<Optional<String>> choices(
            List<CompassRowEntity> rows,
            Enums.Picker picker,
            String words,
            Optional<String> source,
            Supplier<List<Optional<String>>> compute) {
        follow(rows);
        return choices.get(List.of(picker, words, source), unused -> compute.get());
    }

    /** Forgets everything when the rows are not the ones it was worked out from. */
    private void follow(List<CompassRowEntity> rows) {
        boolean same = rows.equals(seen);
        // kept even when equal, so that the next look is a comparison of one reference
        seen = rows;
        if (same) return;
        lines = new BoundedCache<>(1);
        standings = new BoundedCache<>(Constants.Compass.STANDINGS_KEPT);
        choices = new BoundedCache<>(1);
    }
}
