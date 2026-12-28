package com.equivalentaccess.features.economy.domain.formatters;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.domain.entities.CoinAmountEntity;
import com.equivalentaccess.features.economy.domain.entities.CoinEntity;
import com.equivalentaccess.features.economy.domain.entities.MoneyEntity;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;

/** Writes an amount for a player to read. A negative amount is shown as nothing. */
public final class CoinsFormatter {
    /** Holds functions only: never made. */
    private CoinsFormatter() {}

    /**
     * The coins that make up an amount, highest first and without the empty ones; nothing is zero
     * of the lowest. A large number of the highest is shortened, and then stands for all of it.
     */
    public static List<CoinAmountEntity> parts(long amount, MoneyEntity money) {
        long rest = Math.max(0, amount);
        List<CoinAmountEntity> parts = new ArrayList<>();
        List<CoinEntity> coins = money.coins();
        for (int i = coins.size() - 1; i >= 0; i--) {
            CoinEntity coin = coins.get(i);
            long count = rest / coin.value();
            rest %= coin.value();
            if (count == 0 && !(i == 0 && parts.isEmpty())) continue;
            if (i == coins.size() - 1 && count > Constants.Money.SHORTEN_ABOVE) {
                return List.of(new CoinAmountEntity(coin, shortened(count)));
            }
            parts.add(new CoinAmountEntity(coin, String.valueOf(count)));
        }
        return parts;
    }

    /** The same without shortening, for those who need every digit. */
    public static List<CoinAmountEntity> exact(long amount, MoneyEntity money) {
        long rest = Math.max(0, amount);
        List<CoinAmountEntity> parts = new ArrayList<>();
        List<CoinEntity> coins = money.coins();
        for (int i = coins.size() - 1; i >= 0; i--) {
            CoinEntity coin = coins.get(i);
            long count = rest / coin.value();
            rest %= coin.value();
            if (count == 0 && !(i == 0 && parts.isEmpty())) continue;
            String number = NumberFormat.getIntegerInstance(Locale.US).format(count);
            parts.add(new CoinAmountEntity(coin, number));
        }
        return parts;
    }

    /** Whether {@link #parts} shortens this amount, so that it no longer says all of it. */
    public static boolean shortens(long amount, MoneyEntity money) {
        List<CoinEntity> coins = money.coins();
        return Math.max(0, amount) / coins.get(coins.size() - 1).value()
                > Constants.Money.SHORTEN_ABOVE;
    }

    /** A large number as {@code 12.3k}, cut off so that it never says more than there is. */
    private static String shortened(long count) {
        String[] letters = {"k", "M", "B", "T", "Qa", "Qi"};
        long unit = 1_000;
        int letter = 0;
        while (letter < letters.length - 1 && count / unit >= 1_000) {
            unit *= 1_000;
            letter++;
        }
        long whole = count / unit;
        long tenth = count % unit / (unit / 10);
        String number = tenth == 0 || whole >= 100 ? "" + whole : whole + "." + tenth;
        return number + letters[letter];
    }

    /** One part as text, its picture written as the character of the coin font. */
    public static String text(CoinAmountEntity part) {
        CoinEntity coin = part.coin();
        if (coin.icon().isPresent()) {
            return part.number()
                    + "\u00A7f"
                    + Constants.Money.GLYPHS.get(coin.icon().get())
                    + "\u00A7r";
        }
        return coin.before() ? coin.symbol() + part.number() : part.number() + coin.symbol();
    }

    /**
     * The pictures to show moving for an amount: one for each coin in it, highest first, but no
     * more than {@code most} of a kind. A coin written as text does not fly.
     */
    public static List<String> pieces(long amount, int most, MoneyEntity money) {
        long rest = Math.max(0, amount);
        List<String> pieces = new ArrayList<>();
        List<CoinEntity> coins = money.coins();
        for (int i = coins.size() - 1; i >= 0; i--) {
            CoinEntity coin = coins.get(i);
            long count = rest / coin.value();
            rest %= coin.value();
            if (coin.icon().isEmpty()) continue;
            for (int n = 0; n < Math.min(count, most); n++) pieces.add(coin.icon().get());
        }
        return pieces;
    }

    /** The coins as one line. */
    public static String split(long amount, MoneyEntity money) {
        StringJoiner text = new StringJoiner(" ");
        for (CoinAmountEntity part : parts(amount, money)) text.add(text(part));
        return text.toString();
    }
}
