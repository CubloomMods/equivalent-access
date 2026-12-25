package com.equivalentaccess.shared.money;

import com.equivalentaccess.core.constants.MoneyConstants;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.StringJoiner;

/** Writes an amount of copper for a player to read. A negative amount is shown as nothing. */
public final class Coins {
    private Coins() {}

    /** As coins without the empty ones, such as {@code 12g 34s 56c}; nothing is {@code 0c}. */
    public static String split(long copper, CoinSymbols symbols) {
        long amount = Math.max(0, copper);
        long gold = amount / MoneyConstants.COPPER_PER_GOLD;
        long silver = amount % MoneyConstants.COPPER_PER_GOLD / MoneyConstants.COPPER_PER_SILVER;
        long rest = amount % MoneyConstants.COPPER_PER_SILVER;
        StringJoiner text = new StringJoiner(" ");
        if (gold > 0)
            text.add(NumberFormat.getIntegerInstance(Locale.US).format(gold) + symbols.gold());
        if (silver > 0) text.add(silver + symbols.silver());
        if (rest > 0 || amount == 0) text.add(rest + symbols.copper());
        return text.toString();
    }

    /** As gold with the separators of {@code locale}, such as {@code 1.234,5600}. */
    public static String decimal(long copper, Locale locale) {
        NumberFormat format = NumberFormat.getNumberInstance(locale);
        format.setMinimumFractionDigits(MoneyConstants.GOLD_DECIMALS);
        format.setMaximumFractionDigits(MoneyConstants.GOLD_DECIMALS);
        return format.format(BigDecimal.valueOf(Math.max(0, copper), MoneyConstants.GOLD_DECIMALS));
    }
}
