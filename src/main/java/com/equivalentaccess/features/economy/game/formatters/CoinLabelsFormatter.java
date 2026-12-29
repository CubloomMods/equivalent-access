package com.equivalentaccess.features.economy.game.formatters;

import com.equivalentaccess.features.economy.domain.entities.CoinAmountEntity;
import com.equivalentaccess.features.economy.domain.formatters.CoinTextFormatter;
import com.equivalentaccess.features.economy.domain.formatters.CoinsFormatter;
import com.equivalentaccess.features.economy.domain.states.MoneyState;
import java.util.Optional;
import java.util.StringJoiner;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Amounts written in the pack's coins. */
public final class CoinLabelsFormatter {
    /** Holds functions only: never made. */
    private CoinLabelsFormatter() {}

    /** An amount for a screen or a message. */
    public static MutableComponent component(long amount) {
        return Component.literal(text(amount));
    }

    /** The same as plain text, such as for measuring a line. */
    public static String text(long amount) {
        return CoinsFormatter.split(amount, MoneyState.current());
    }

    /** A text with its coin marks written out. */
    public static String expand(String text) {
        return CoinTextFormatter.expand(text, MoneyState.current());
    }

    /** Every digit of an amount with the coins' pictures, only when the screen's text cuts some. */
    public static Optional<Component> full(long amount) {
        if (!CoinsFormatter.shortens(amount, MoneyState.current())) return Optional.empty();
        StringJoiner text = new StringJoiner(" ");
        for (CoinAmountEntity part : CoinsFormatter.exact(amount, MoneyState.current())) {
            text.add(CoinsFormatter.text(part));
        }
        return Optional.of(Component.literal(text.toString()));
    }

    /** Every digit for a command: symbols as written, picture coins by name for the console. */
    public static MutableComponent readable(long amount) {
        MutableComponent text = Component.empty();
        for (CoinAmountEntity part : CoinsFormatter.exact(amount, MoneyState.current())) {
            if (!text.getSiblings().isEmpty()) text.append(" ");
            if (part.coin().icon().isPresent()) {
                text.append(named(part));
            } else {
                text.append(CoinsFormatter.text(part));
            }
        }
        return text;
    }

    /** An amount for the narrator: every digit, and the coins by name. */
    public static MutableComponent spoken(long amount) {
        MutableComponent text = Component.empty();
        for (CoinAmountEntity part : CoinsFormatter.exact(amount, MoneyState.current())) {
            if (!text.getSiblings().isEmpty()) text.append(" ");
            text.append(named(part));
        }
        return text;
    }

    /** So many of a coin, by its name. */
    private static MutableComponent named(CoinAmountEntity part) {
        String name = part.coin().name();
        return Component.literal(part.number() + " ")
                .append(Component.translatableWithFallback(name, name));
    }
}
