package com.equivalentaccess.features.economy.money.domain.formatters;

import com.equivalentaccess.features.economy.money.domain.entities.CoinFormatsEntity;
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

    /** The mark that stands for an amount of copper. */
    public static String mark(long copper) {
        return "{coins:" + Math.max(0, copper) + "}";
    }

    /**
     * The text with every mark written as coins; a number too large for a long is left as it is.
     */
    public static String expand(String text, CoinFormatsEntity formats) {
        return MARK.matcher(text)
                .replaceAll(found -> {
                    try {
                        long copper = Long.parseLong(found.group(1));
                        return Matcher.quoteReplacement(CoinsFormatter.split(copper, formats));
                    } catch (NumberFormatException ex) {
                        return Matcher.quoteReplacement(found.group());
                    }
                });
    }
}
