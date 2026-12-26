package com.equivalentaccess.features.economy.condition.domain;

import com.equivalentaccess.features.economy.money.domain.CoinText;
import com.equivalentaccess.shared.text.Fmt;
import java.util.Optional;

/** How requirements on statistics are worded. */
public final class StatText {
    /** Holds functions only: never made. */
    private StatText() {}

    /** A few characters for a narrow line, such as "100 coins/min". */
    public static String brief(String stat, long value) {
        Optional<String> killed = KilledStat.entity(stat);
        if (killed.isPresent()) return KilledStat.brief(killed.get(), value);
        return switch (stat) {
            case "income" -> CoinText.mark(value) + "/min";
            case "holdings" -> Fmt.full(value) + " holdings";
            case "earned" -> CoinText.mark(value) + " earned";
            default -> CoinText.mark(value);
        };
    }

    /** Wording for a sentence, such as "an income of 1,000 coins/min". */
    public static String full(String stat, long value) {
        Optional<String> killed = KilledStat.entity(stat);
        if (killed.isPresent()) return KilledStat.describe(killed.get(), value);
        return switch (stat) {
            case "income" -> "an income of " + CoinText.mark(value) + "/min";
            case "holdings" -> Fmt.full(value) + " holdings";
            case "earned" -> CoinText.mark(value) + " earned in total";
            default -> CoinText.mark(value) + " in your account";
        };
    }
}
