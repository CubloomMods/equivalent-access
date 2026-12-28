package com.equivalentaccess.features.economy.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.domain.entities.MoneyEntity;
import com.google.gson.JsonParser;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CoinModel}. */
class CoinModelTest {
    /** The money of a file holding these coins. */
    private static MoneyEntity coins(String coins) {
        return CoinModel.money(
                JsonParser.parseString("{\"money\":{\"coins\":[" + coins + "]}}")
                        .getAsJsonObject());
    }

    /** Cases for {@code money()}. */
    @Nested
    @DisplayName("Method money() behaves correctly")
    class Money {
        /** A file that says nothing keeps the mod's coins. */
        @Test
        void moneyWithoutTheFieldIsTheModsCoins() {
            assertEquals(MoneyEntity.DEFAULT, CoinModel.money(new com.google.gson.JsonObject()));
        }

        /** Each coin is worth so many of the one before. */
        @Test
        void moneyMultipliesEachStep() {
            MoneyEntity money =
                    coins(
                            "{\"name\":\"a\",\"icon\":\"copper\"},"
                                    + "{\"name\":\"b\",\"symbol\":\"$\",\"before\":true,\"worth\":10},"
                                    + "{\"name\":\"c\",\"icon\":\"gold\",\"worth\":100},"
                                    + "{\"name\":\"d\",\"icon\":\"emerald\",\"worth\":10000}");

            assertEquals(
                    List.of(1L, 10L, 1_000L, 10_000_000L),
                    money.coins().stream().map(c -> c.value()).toList());
            assertEquals(true, money.coins().get(1).before());
        }

        /** Coins that cannot be used leave the mod's own. */
        @Test
        void moneyThatCannotBeUsedIsTheModsCoins() {
            String first = "{\"name\":\"a\",\"symbol\":\"a\"}";
            for (String wrong :
                    List.of(
                            "",
                            "{\"name\":\"a\"}",
                            "{\"name\":\"a\",\"icon\":\"gold\",\"symbol\":\"$\"}",
                            "{\"name\":\"a\",\"icon\":\"ruby\"}",
                            "{\"symbol\":\"a\"}",
                            first + ",{\"name\":\"b\",\"symbol\":\"b\"}",
                            first + ",{\"name\":\"b\",\"symbol\":\"b\",\"worth\":1}",
                            first + ",{\"name\":\"b\",\"symbol\":\"b\",\"worth\":10001}",
                            first + (",{\"name\":\"b\",\"symbol\":\"b\",\"worth\":2}").repeat(4))) {
                assertEquals(MoneyEntity.DEFAULT, coins(wrong), wrong);
            }
        }
    }
}
