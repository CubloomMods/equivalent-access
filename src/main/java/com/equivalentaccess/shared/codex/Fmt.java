package com.equivalentaccess.shared.codex;

import java.text.NumberFormat;
import java.util.Locale;

/** Number formatting for the Codex screens. */
public final class Fmt {
    private Fmt() {}

    public static String full(long v) {
        return NumberFormat.getIntegerInstance(Locale.US).format(v);
    }

    /**
     * 150,000 stays as is; 1,200,000 -> 1.2M; 15,000,000,000 -> 15B. Keeps buttons and rows short.
     */
    public static String compact(long v) {
        if (v >= 1_000_000_000L) return trim(v / 1e9) + "B";
        if (v >= 1_000_000L) return trim(v / 1e6) + "M";
        return full(v);
    }

    private static String trim(double d) {
        return d == Math.floor(d) ? String.valueOf((long) d) : String.format(Locale.US, "%.1f", d);
    }
}
