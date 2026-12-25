package com.equivalentaccess.features.condition.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link StatText}. */
class StatTextTest {

    /** Cases for {@code brief()}. */
    @Nested
    @DisplayName("Method brief() behaves correctly")
    class BriefCalls {
        /** Narrow lines still have to say what is counted. */
        @Test
        void briefNamesTheUnitOfEachStatistic() {
            assertEquals("1,000 EMC/min", StatText.brief("income", 1_000));
            assertEquals("3 generators", StatText.brief("generators", 3));
            assertEquals("5 earned", StatText.brief("earned", 5));
            assertEquals("7 EMC", StatText.brief("emc", 7));
        }

        /** Kills are worded by creature, not by unit. */
        @Test
        void briefWordsAKilledStatisticAsDefeating() {
            assertEquals("Defeat Goblin x3", StatText.brief("killed:m:goblin", 3));
        }
    }

    /** Cases for {@code full()}. */
    @Nested
    @DisplayName("Method full() behaves correctly")
    class FullCalls {
        /** Tooltips need wording that fits after "Reach". */
        @Test
        void fullWordsEachStatisticForASentence() {
            assertEquals("an income of 1,000 EMC/min", StatText.full("income", 1_000));
            assertEquals("5 EMC earned in total", StatText.full("earned", 5));
            assertEquals("7 EMC in your account", StatText.full("emc", 7));
        }
    }
}
