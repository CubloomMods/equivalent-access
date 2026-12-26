package com.equivalentaccess.shared.text.formatters;

import java.text.NumberFormat;
import java.util.Locale;

/** Number formatting for the Codex and item names. */
public final class NumberFormatter {
    /** Holds functions only: never made. */
    private NumberFormatter() {}

    /** With thousands separators, such as 1,200,000. */
    public static String full(long value) {
        return NumberFormat.getIntegerInstance(Locale.US).format(value);
    }

    /** 150,000 stays as is; 1,200,000 becomes 1.2M and 15,000,000,000 becomes 15B. */
    public static String compact(long value) {
        if (value >= 1_000_000_000L) return trim(value / 1e9) + "B";
        if (value >= 1_000_000L) return trim(value / 1e6) + "M";
        return full(value);
    }

    /** Like {@link #compact}, but from 10,000 also in thousands: 80,000 becomes 80k. */
    public static String compactThousands(long value) {
        if (value >= 10_000L && value < 1_000_000L) return trim(value / 1e3) + "k";
        return compact(value);
    }

    /** A number without a needless decimal. */
    private static String trim(double d) {
        return d == Math.floor(d) ? String.valueOf((long) d) : String.format(Locale.US, "%.1f", d);
    }
}
