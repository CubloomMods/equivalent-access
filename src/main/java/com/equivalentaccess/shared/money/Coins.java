package com.equivalentaccess.shared.money;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.constants.MoneyConstants;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;

/** Writes an amount of copper for a player to read. A negative amount is shown as nothing. */
public final class Coins {
    private Coins() {}

    /** The coins that make up an amount, without the empty ones; nothing is zero copper. */
    public static List<CoinAmount> parts(long copper) {
        long amount = Math.max(0, copper);
        long gold = amount / MoneyConstants.COPPER_PER_GOLD;
        long silver = amount % MoneyConstants.COPPER_PER_GOLD / MoneyConstants.COPPER_PER_SILVER;
        long rest = amount % MoneyConstants.COPPER_PER_SILVER;
        List<CoinAmount> parts = new ArrayList<>();
        if (gold > 0) {
            String number = NumberFormat.getIntegerInstance(Locale.US).format(gold);
            parts.add(new CoinAmount(Enums.Coin.GOLD, number));
        }
        if (silver > 0) parts.add(new CoinAmount(Enums.Coin.SILVER, String.valueOf(silver)));
        if (rest > 0 || amount == 0) {
            parts.add(new CoinAmount(Enums.Coin.COPPER, String.valueOf(rest)));
        }
        return parts;
    }

    /** The coins as one line, such as {@code 12g 34s 56c}. */
    public static String split(long copper, CoinFormats formats) {
        StringJoiner text = new StringJoiner(" ");
        for (CoinAmount part : parts(copper)) {
            text.add(String.format(Locale.US, formats.of(part.coin()), part.number()));
        }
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
