package com.equivalentaccess.features.economy.money.domain.entities;

/** How an amount of each coin is written, such as {@code %sg}; a language file may change them. */
public record CoinFormatsEntity(String gold, String silver, String copper) {
    /** The format of one coin. */
    public String of(com.equivalentaccess.core.constants.Enums.Coin coin) {
        return switch (coin) {
            case GOLD -> gold;
            case SILVER -> silver;
            case COPPER -> copper;
        };
    }
}
