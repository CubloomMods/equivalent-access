package com.equivalentaccess.features.economy.domain.entities;

import com.equivalentaccess.core.constants.Constants;
import java.util.List;
import java.util.Optional;

/** The pack's coins, lowest first: balances and prices are counted in the first. */
public record MoneyEntity(List<CoinEntity> coins) {
    /** Copper, silver and gold, a hundred of each making the next. */
    public static final MoneyEntity DEFAULT =
            new MoneyEntity(
                    List.of(
                            pictured("copper", 1),
                            pictured("silver", Constants.Money.COPPER_PER_SILVER),
                            pictured("gold", Constants.Money.COPPER_PER_GOLD)));

    /** Keeps its own copy. */
    public MoneyEntity {
        coins = List.copyOf(coins);
        if (coins.isEmpty()) throw new IllegalArgumentException("Money needs a coin");
    }

    /** One of the mod's coins, with its own picture and name. */
    private static CoinEntity pictured(String kind, long value) {
        return new CoinEntity(
                "coin.equivalent_access.name." + kind, Optional.of(kind), "", false, value);
    }
}
