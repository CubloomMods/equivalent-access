package com.equivalentaccess.features.economy.condition.domain;

/** Number formatting for requirement texts: whole numbers without decimals, others with one. */
final class Numbers {
    /** Holds functions only: never made. */
    private Numbers() {}

    /** Without decimals when whole, else with one. */
    static String plain(double value) {
        return value == Math.rint(value)
                ? Long.toString((long) value)
                : String.format(java.util.Locale.ROOT, "%.1f", value);
    }
}
