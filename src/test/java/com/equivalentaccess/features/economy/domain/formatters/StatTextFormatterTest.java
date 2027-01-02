package com.equivalentaccess.features.economy.domain.formatters;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link StatTextFormatter}. */
class StatTextFormatterTest {

    /** Cases for {@code brief()}. */
    @Nested
    @DisplayName("Method brief() behaves correctly")
    class BriefCalls {
        /** Narrow lines still have to say what is counted. */
        @Test
        void briefNamesTheUnitOfEachStatistic() {
            assertEquals("{coins:1000}/min", StatTextFormatter.brief("income", 1_000));
            assertEquals("3 stories", StatTextFormatter.brief("stories", 3));
            assertEquals("{coins:5} earned", StatTextFormatter.brief("earned", 5));
            assertEquals("{coins:7}", StatTextFormatter.brief("coins", 7));
        }

        /** Kills are worded by creature, not by unit. */
        @Test
        void briefWordsAKilledStatisticAsDefeating() {
            assertEquals("Defeat Goblin x3", StatTextFormatter.brief("killed:m:goblin", 3));
        }
    }

    /** Cases for {@code full()}. */
    @Nested
    @DisplayName("Method full() behaves correctly")
    class FullCalls {
        /** Tooltips need wording that fits after "Reach". */
        @Test
        void fullWordsEachStatisticForASentence() {
            assertEquals("an income of {coins:1000}/min", StatTextFormatter.full("income", 1_000));
            assertEquals("{coins:5} earned in total", StatTextFormatter.full("earned", 5));
            assertEquals("{coins:7} in your account", StatTextFormatter.full("coins", 7));
            assertEquals("3 stories", StatTextFormatter.full("stories", 3));
        }
    }

    @Nested
    @DisplayName("Method full() with a keepsake behaves correctly")
    class Keepsakes {
        @Test
        void fullWritesMiningKillingAndWalking() {
            assertEquals(
                    "mining 2 Iron Ore", StatTextFormatter.full("mined:minecraft:iron_ore", 2));
            assertEquals("defeating 100 creatures", StatTextFormatter.full("killed", 100));
            assertEquals("walking 5,000 blocks", StatTextFormatter.full("walked", 5000));
        }

        @Test
        void briefWritesMiningKillingAndWalking() {
            assertEquals("Mine 64 Logs", StatTextFormatter.brief("mined:#minecraft:logs", 64));
            assertEquals("Defeat 100", StatTextFormatter.brief("killed", 100));
            assertEquals("Walk 5,000", StatTextFormatter.brief("walked", 5000));
        }
    }
}
