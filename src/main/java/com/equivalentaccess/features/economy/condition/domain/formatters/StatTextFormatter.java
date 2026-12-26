package com.equivalentaccess.features.economy.condition.domain.formatters;

import com.equivalentaccess.features.economy.condition.domain.parsers.KilledStatParser;
import com.equivalentaccess.features.economy.money.domain.formatters.CoinTextFormatter;
import com.equivalentaccess.shared.text.formatters.NumberFormatter;
import java.util.Optional;

/** How requirements on statistics are worded. */
public final class StatTextFormatter {
    /** Holds functions only: never made. */
    private StatTextFormatter() {}

    /** A few characters for a narrow line, such as "100 coins/min". */
    public static String brief(String stat, long value) {
        Optional<String> killed = KilledStatParser.entity(stat);
        if (killed.isPresent()) return KilledStatParser.brief(killed.get(), value);
        return switch (stat) {
            case "income" -> CoinTextFormatter.mark(value) + "/min";
            case "holdings" -> NumberFormatter.full(value) + " holdings";
            case "earned" -> CoinTextFormatter.mark(value) + " earned";
            default -> CoinTextFormatter.mark(value);
        };
    }

    /** Wording for a sentence, such as "an income of 1,000 coins/min". */
    public static String full(String stat, long value) {
        Optional<String> killed = KilledStatParser.entity(stat);
        if (killed.isPresent()) return KilledStatParser.describe(killed.get(), value);
        return switch (stat) {
            case "income" -> "an income of " + CoinTextFormatter.mark(value) + "/min";
            case "holdings" -> NumberFormatter.full(value) + " holdings";
            case "earned" -> CoinTextFormatter.mark(value) + " earned in total";
            default -> CoinTextFormatter.mark(value) + " in your account";
        };
    }
}
