package com.equivalentaccess.features.surveyor.client.calculators;

import com.equivalentaccess.core.constants.Constants;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/** Works out which files may draw a layer of a compass. */
public final class CompassArtCalculator {
    /** What a look may be called, so that it is a legal path. */
    private static final Pattern LEGAL = Pattern.compile("[a-z0-9_.-]+(/[a-z0-9_.-]+)*");

    /** No instances: only static members. */
    private CompassArtCalculator() {}

    /** The paths to try, the look's own first and the default last. */
    public static List<String> paths(String look, String layer) {
        String fallback = path(Constants.Compass.DEFAULT_LOOK, layer);
        if (!LEGAL.matcher(look).matches()) return List.of(fallback);
        return List.of(path(look, layer), fallback);
    }

    /** The id of the whole model a pack may give a look, empty for an illegal name. */
    public static Optional<String> model(String look) {
        return LEGAL.matcher(look).matches()
                ? Optional.of(Constants.Compass.MODEL_FOLDER + "/" + look)
                : Optional.empty();
    }

    /** The file of one layer of one look. */
    private static String path(String look, String layer) {
        return Constants.Compass.ART_FOLDER + look + "/" + layer + ".png";
    }
}
