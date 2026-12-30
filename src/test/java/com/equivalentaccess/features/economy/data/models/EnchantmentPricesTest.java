package com.equivalentaccess.features.economy.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.domain.calculators.SteepTablesCalculator;
import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.ListRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import com.equivalentaccess.shared.config.datasources.ExampleFilesDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of the enchantment prices a new config folder gets. */
class EnchantmentPricesTest {
    /**
     * The enchantments librarians sell, each with its highest level, from the game's {@code
     * tradeable} tag.
     */
    private static final Map<String, Integer> SOLD = sold();

    /** Those of them that cost double, from the game's {@code double_trade_price} tag. */
    private static final List<String> DOUBLE = List.of("frost_walker", "mending");

    /** The shipped values file, read. */
    private static ValuesModel shipped() throws ConfigException {
        String name = "economy/values.json";
        String text =
                ExampleFilesDataSource.shipped(
                                Constants.Config.SHIPPED_EXAMPLES_ROOT, List.of(name))
                        .get(name);
        return ValuesModel.fromJson(JsonParser.parseString(text).getAsJsonObject());
    }

    /** The shipped rule of the entry. */
    private static ListRuleEntity rule(String key) throws ConfigException {
        List<ValueRuleEntity> rules = shipped().toOverrides().rules().get(key);
        return (ListRuleEntity) rules.get(0);
    }

    /** Every enchantment a librarian sells with its highest level. */
    private static Map<String, Integer> sold() {
        Map<String, Integer> sold = new java.util.HashMap<>();
        String listed =
                "aqua_affinity:1 bane_of_arthropods:5 blast_protection:4 breach:4 channeling:1"
                        + " density:5 depth_strider:3 efficiency:5 feather_falling:4 fire_aspect:2"
                        + " fire_protection:4 flame:1 fortune:3 frost_walker:2 impaling:5"
                        + " infinity:1 knockback:2 looting:3 loyalty:3 luck_of_the_sea:3 lure:3"
                        + " mending:1 multishot:1 piercing:4 power:5 projectile_protection:4"
                        + " protection:4 punch:2 quick_charge:3 respiration:3 riptide:3"
                        + " sharpness:5 silk_touch:1 smite:5 sweeping_edge:3 thorns:3"
                        + " unbreaking:3";
        for (String one : listed.split(" ", -1)) {
            String[] parts = one.split(":", -1);
            sold.put(parts[0], Integer.parseInt(parts[1]));
        }
        return sold;
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** Books and gear are priced alike, and no price lets joining two make money. */
        @Test
        void fromJsonOfTheShippedRulesPricesBooksAndGearAlike() throws ConfigException {
            ListRuleEntity book = rule("minecraft:enchanted_book");
            ListRuleEntity gear = rule("#minecraft:enchantable/durability");

            assertEquals(List.of(), shipped().problems());
            assertEquals(book.prices(), gear.prices());
            assertEquals(book.perLevel(), gear.perLevel());
            assertEquals(
                    List.of(), SteepTablesCalculator.problems(shipped().toOverrides().rules()));
            // the librarians' 37 and the three only found, curses left out
            assertEquals(40, book.prices().size());
        }

        /**
         * A librarian asks at least {@code 2 + 3 * level} emeralds, so no book sells for more than
         * those emeralds cost in the Codex.
         */
        @Test
        void fromJsonOfTheShippedRulesMakesNoMoneyFromALibrariansBook() throws ConfigException {
            ListRuleEntity book = rule("minecraft:enchanted_book");
            double emerald = 2000;

            SOLD.forEach((name, levels) -> {
                for (int level = 1; level <= levels; level++) {
                    AmountEntity worth =
                            book.prices().get(name).at(AmountEntity.of(level), book.perLevel());
                    double sale = worth.numerator().doubleValue() * 0.75;
                    double cost = (2 + 3 * level) * (DOUBLE.contains(name) ? 2 : 1) * emerald;

                    assertTrue(sale <= cost, name + " " + level);
                }
            });
        }
    }
}
