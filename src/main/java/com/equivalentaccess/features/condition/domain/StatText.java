package com.equivalentaccess.features.condition.domain;

import java.util.Locale;
import java.util.Optional;

/** How requirements on statistics are worded. */
public final class StatText {
    private StatText() {}

    /** A few characters for a narrow line, such as "100 EMC/min". */
    public static String brief(String stat, long value) {
        Optional<String> killed = KilledStat.entity(stat);
        if (killed.isPresent()) return KilledStat.brief(killed.get(), value);
        String n = String.format(Locale.US, "%,d", value);
        return switch (stat) {
            case "income" -> n + " EMC/min";
            case "generators" -> n + " generators";
            case "earned" -> n + " earned";
            default -> n + " EMC";
        };
    }

    /** Wording for a sentence, such as "an income of 1,000 EMC/min". */
    public static String full(String stat, long value) {
        Optional<String> killed = KilledStat.entity(stat);
        if (killed.isPresent()) return KilledStat.describe(killed.get(), value);
        String n = String.format(Locale.US, "%,d", value);
        return switch (stat) {
            case "income" -> "an income of " + n + " EMC/min";
            case "generators" -> n + " generators";
            case "earned" -> n + " EMC earned in total";
            default -> n + " EMC in your account";
        };
    }
}
