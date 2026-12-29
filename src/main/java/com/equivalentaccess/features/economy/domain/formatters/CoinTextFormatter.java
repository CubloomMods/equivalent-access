package com.equivalentaccess.features.economy.domain.formatters;

import com.equivalentaccess.features.economy.domain.entities.MoneyEntity;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Text written on the server with coin amounts left as marks, so that the client writes them with
 * its own language.
 */
public final class CoinTextFormatter {
    /** A coin amount written inside a text. */
    private static final Pattern MARK = Pattern.compile("\\{coins:(\\d{1,19})}");

    /** Holds functions only: never made. */
    private CoinTextFormatter() {}

    /** The mark that stands for an amount of money. */
    public static String mark(long amount) {
        return "{coins:" + Math.max(0, amount) + "}";
    }

    /**
     * The text with every mark written as coins; a number too large for a long is left as it is.
     */
    public static String expand(String text, MoneyEntity money) {
        return MARK.matcher(text)
                .replaceAll(found -> {
                    try {
                        long amount = Long.parseLong(found.group(1));
                        return Matcher.quoteReplacement(CoinsFormatter.split(amount, money));
                    } catch (NumberFormatException ex) {
                        return Matcher.quoteReplacement(found.group());
                    }
                });
    }
}
