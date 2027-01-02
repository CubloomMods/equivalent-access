package com.equivalentaccess.shared.platform.calculators;

import java.util.Optional;
import java.util.regex.Pattern;

/** Works out which model a resource pack may give an item holding a certain id. */
public final class PackModelCalculator {
    /** What an id may be, so that it is a legal path. */
    private static final Pattern LEGAL = Pattern.compile("[a-z0-9_.-]+(/[a-z0-9_.-]+)*");

    /** No instances: only static members. */
    private PackModelCalculator() {}

    /**
     * The model of {@code item} holding {@code id}, such as {@code item/keepsake/roxy_lessons};
     * empty for an id that cannot be a path. The colon of a creature id becomes a folder.
     */
    public static Optional<String> path(String item, String id) {
        String name = id.replace(':', '/');
        return LEGAL.matcher(name).matches()
                ? Optional.of(folder(item) + "/" + name)
                : Optional.empty();
    }

    /** The folder of an item's models by id. */
    public static String folder(String item) {
        return "item/" + item;
    }
}
