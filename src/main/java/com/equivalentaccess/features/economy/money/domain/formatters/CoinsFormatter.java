package com.equivalentaccess.features.economy.money.domain.formatters;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.economy.money.domain.entities.CoinAmountEntity;
import com.equivalentaccess.features.economy.money.domain.entities.CoinFormatsEntity;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;

/** Writes an amount of copper for a player to read. A negative amount is shown as nothing. */
public final class CoinsFormatter {
    /** Holds functions only: never made. */
    private CoinsFormatter() {}

    /** The coins that make up an amount, without the empty ones; nothing is zero copper. */
    public static List<CoinAmountEntity> parts(long copper) {
        long amount = Math.max(0, copper);
        long gold = amount / Constants.Money.COPPER_PER_GOLD;
        long silver = amount % Constants.Money.COPPER_PER_GOLD / Constants.Money.COPPER_PER_SILVER;
        long rest = amount % Constants.Money.COPPER_PER_SILVER;
        List<CoinAmountEntity> parts = new ArrayList<>();
        if (gold > 0) {
            String number = NumberFormat.getIntegerInstance(Locale.US).format(gold);
            parts.add(new CoinAmountEntity(Enums.Coin.GOLD, number));
        }
        if (silver > 0) parts.add(new CoinAmountEntity(Enums.Coin.SILVER, String.valueOf(silver)));
        if (rest > 0 || amount == 0) {
            parts.add(new CoinAmountEntity(Enums.Coin.COPPER, String.valueOf(rest)));
        }
        return parts;
    }

    /**
     * The coins to show moving for an amount: one for each coin in it, highest first, but no more
     * than {@code most} of a kind. Nothing moves for nothing.
     */
    public static List<Enums.Coin> pieces(long copper, int most) {
        long amount = Math.max(0, copper);
        long gold = amount / Constants.Money.COPPER_PER_GOLD;
        long silver = amount % Constants.Money.COPPER_PER_GOLD / Constants.Money.COPPER_PER_SILVER;
        long rest = amount % Constants.Money.COPPER_PER_SILVER;
        List<Enums.Coin> pieces = new ArrayList<>();
        for (int i = 0; i < Math.min(gold, most); i++) pieces.add(Enums.Coin.GOLD);
        for (int i = 0; i < Math.min(silver, most); i++) pieces.add(Enums.Coin.SILVER);
        for (int i = 0; i < Math.min(rest, most); i++) pieces.add(Enums.Coin.COPPER);
        return pieces;
    }

    /** The coins as one line, such as {@code 12g 34s 56c}. */
    public static String split(long copper, CoinFormatsEntity formats) {
        StringJoiner text = new StringJoiner(" ");
        for (CoinAmountEntity part : parts(copper)) {
            text.add(String.format(Locale.US, formats.of(part.coin()), part.number()));
        }
        return text.toString();
    }
}
