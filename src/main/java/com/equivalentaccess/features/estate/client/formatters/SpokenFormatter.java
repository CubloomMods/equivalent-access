package com.equivalentaccess.features.estate.client.formatters;

import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import net.minecraft.network.chat.Component;

/** What the narrator says on the Estate, where coins are words rather than pictures. */
public final class SpokenFormatter {
    /** Only the static wording is used. */
    private SpokenFormatter() {}

    /** A line for the narrator. */
    public static Component words(String key, Object... args) {
        return Component.translatable("narration.equivalent_access.estate." + key, args);
    }

    /** A sum of copper such as "12 gold 5 copper". */
    public static Component coins(long copper) {
        return CoinLabelsFormatter.spoken(copper);
    }
}
