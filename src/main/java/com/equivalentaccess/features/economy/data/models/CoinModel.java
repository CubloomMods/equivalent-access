package com.equivalentaccess.features.economy.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.domain.entities.CoinEntity;
import com.equivalentaccess.features.economy.domain.entities.MoneyEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** The {@code money} object of {@code economy/settings.json}: the coins, lowest first. */
public final class CoinModel {
    /** Holds functions only: never made. */
    private CoinModel() {}

    /**
     * The coins of the file, or the mod's own without {@code money}. Coins that do not add up are
     * logged and the mod's own are used.
     */
    public static MoneyEntity money(JsonObject root) {
        if (!root.has("money")) return MoneyEntity.DEFAULT;
        try {
            return read(root);
        } catch (RuntimeException ex) {
            Constants.Mod.LOG.error(
                    "economy/settings.json: the money cannot be used, so the mod's coins are: {}",
                    ex.getMessage());
            return MoneyEntity.DEFAULT;
        }
    }

    /** Why the file's coins cannot be used; nothing when they can or there are none. */
    public static List<String> problems(JsonObject root) {
        if (!root.has("money")) return List.of();
        try {
            read(root);
            return List.of();
        } catch (RuntimeException ex) {
            return List.of("the money cannot be used: " + ex.getMessage());
        }
    }

    /** The coins of {@code money}; anything that does not add up throws. */
    private static MoneyEntity read(JsonObject root) {
        List<CoinEntity> coins = new ArrayList<>();
        long value = 1;
        for (JsonElement element : root.getAsJsonObject("money").getAsJsonArray("coins")) {
            JsonObject coin = element.getAsJsonObject();
            if (!coins.isEmpty()) value *= worth(coin);
            coins.add(coin(coin, value));
        }
        if (coins.size() > Constants.Money.MOST_COINS) {
            throw new IllegalArgumentException("more than 4 coins");
        }
        return new MoneyEntity(coins);
    }

    /** How many of the coin before make one of this. */
    private static long worth(JsonObject coin) {
        long worth = coin.get("worth").getAsBigDecimal().longValueExact();
        if (worth < 2 || worth > Constants.Money.MOST_WORTH) {
            throw new IllegalArgumentException("worth must be from 2 to 10000, not " + worth);
        }
        return worth;
    }

    /** One coin, shown as a picture or as a symbol. */
    private static CoinEntity coin(JsonObject coin, long value) {
        Optional<String> icon =
                coin.has("icon") ? Optional.of(coin.get("icon").getAsString()) : Optional.empty();
        String symbol = coin.has("symbol") ? coin.get("symbol").getAsString() : "";
        if (icon.isPresent() == !symbol.isEmpty()) {
            throw new IllegalArgumentException("a coin needs an icon or a symbol, not both");
        }
        if (icon.filter(name -> !Constants.Money.GLYPHS.containsKey(name)).isPresent()) {
            throw new IllegalArgumentException("unknown icon " + icon.get());
        }
        return new CoinEntity(
                coin.get("name").getAsString(),
                icon,
                symbol,
                coin.has("before") && coin.get("before").getAsBoolean(),
                value);
    }
}
