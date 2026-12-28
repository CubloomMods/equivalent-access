package com.equivalentaccess.features.surveyor.client.calculators;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.entities.CompassIconsEntity;
import java.util.Optional;
import java.util.function.Predicate;

/** Picks the item drawn for a source or a dimension: the pack's, else the mod's own. */
public final class CompassIconCalculator {
    /** No instances: only static members. */
    private CompassIconCalculator() {}

    /** A source's icon, or everything's; empty when its first letter is to be drawn. */
    public static Optional<String> source(
            Optional<String> source, CompassIconsEntity icons, Predicate<String> item) {
        if (source.isEmpty()) return Optional.of(Constants.Compass.EVERYTHING_ICON);
        return Optional.ofNullable(icons.sources().get(source.get()))
                .filter(item)
                .or(() -> Optional.ofNullable(Constants.Compass.SOURCE_ICONS.get(source.get())));
    }

    /** A category's icon: the pack's, else the mod's own. */
    public static String category(
            String category, CompassIconsEntity icons, Predicate<String> item) {
        return Optional.ofNullable(icons.categories().get(category))
                .filter(item)
                .orElseGet(() ->
                        Constants.Compass.CATEGORY_ICONS.getOrDefault(
                                category, Constants.Compass.CATEGORY_ICON));
    }

    /** A dimension's icon, or any dimension's. */
    public static String dimension(
            Optional<String> dimension, CompassIconsEntity icons, Predicate<String> item) {
        if (dimension.isEmpty()) return Constants.Compass.ANYWHERE_ICON;
        return Optional.ofNullable(icons.dimensions().get(dimension.get()))
                .filter(item)
                .orElseGet(() ->
                        Constants.Compass.DIMENSION_ICONS.getOrDefault(
                                dimension.get(), Constants.Compass.DIMENSION_ICON));
    }
}
