package com.equivalentaccess.features.economy.money.game.formatters;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.economy.money.domain.entities.CoinAmountEntity;
import com.equivalentaccess.features.economy.money.domain.entities.CoinFormatsEntity;
import com.equivalentaccess.features.economy.money.domain.formatters.CoinsFormatter;
import java.util.Locale;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Coin amounts written with the language files, which a resource pack can change. */
public final class CoinLabelsFormatter {
    /** The start of every coin's text key. */
    private static final String KEY = "coin.equivalent_access.";

    /** Holds functions only: never made. */
    private CoinLabelsFormatter() {}

    /** For text sent to a player: the client writes the coins in its own language. */
    public static MutableComponent component(long copper) {
        MutableComponent text = Component.empty();
        for (CoinAmountEntity part : CoinsFormatter.parts(copper)) {
            if (!text.getSiblings().isEmpty()) text.append(" ");
            text.append(Component.translatable(key(part.coin()), part.number()));
        }
        return text;
    }

    /** The formats of the current language, for text that is drawn on the client. */
    public static CoinFormatsEntity formats() {
        Language language = Language.getInstance();
        return new CoinFormatsEntity(
                language.getOrDefault(key(Enums.Coin.GOLD)),
                language.getOrDefault(key(Enums.Coin.SILVER)),
                language.getOrDefault(key(Enums.Coin.COPPER)));
    }

    /** The text key of one coin. */
    private static String key(Enums.Coin coin) {
        return KEY + coin.name().toLowerCase(Locale.ROOT);
    }
}
