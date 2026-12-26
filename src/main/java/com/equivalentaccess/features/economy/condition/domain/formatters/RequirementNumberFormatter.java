package com.equivalentaccess.features.economy.condition.domain.formatters;

/** Number formatting for requirement texts: whole numbers without decimals, others with one. */
public final class RequirementNumberFormatter {
    /** Holds functions only: never made. */
    private RequirementNumberFormatter() {}

    /** Without decimals when whole, else with one. */
    public static String plain(double value) {
        return value == Math.rint(value)
                ? Long.toString((long) value)
                : String.format(java.util.Locale.ROOT, "%.1f", value);
    }
}
