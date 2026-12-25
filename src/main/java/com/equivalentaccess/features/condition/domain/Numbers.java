package com.equivalentaccess.features.condition.domain;

/** Number formatting for requirement texts: whole numbers without decimals, others with one. */
final class Numbers {
    private Numbers() {}

    static String plain(double value) {
        return value == Math.rint(value)
                ? Long.toString((long) value)
                : String.format(java.util.Locale.ROOT, "%.1f", value);
    }
}
