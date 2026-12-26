package com.equivalentaccess.features.economy.condition.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link KilledStat}. */
class KilledStatTest {

    /** Cases for {@code entity()}. */
    @Nested
    @DisplayName("Method entity() behaves correctly")
    class EntityCalls {
        /** Only killed stats are recognised. */
        @Test
        void entityReturnsTheIdOnlyForKilledStatistics() {
            assertEquals(
                    Optional.of("mushoku_tensei:goblin"),
                    KilledStat.entity("killed:mushoku_tensei:goblin"));
            assertEquals(Optional.empty(), KilledStat.entity("coins"));
            assertEquals(Optional.empty(), KilledStat.entity("killed:"));
        }
    }

    /** Cases for {@code name()}. */
    @Nested
    @DisplayName("Method name() behaves correctly")
    class NameCalls {
        /** Names are readable. */
        @Test
        void nameTurnsAnIdIntoWords() {
            assertEquals("Goblin", KilledStat.name("mushoku_tensei:goblin"));
            assertEquals("Terminate Boar", KilledStat.name("mushoku_tensei:terminate_boar"));
        }
    }

    /** Cases for {@code describe()}. */
    @Nested
    @DisplayName("Method describe() behaves correctly")
    class DescribeCalls {
        /** Descriptions follow the count. */
        @Test
        void describeAndBriefFollowTheCount() {
            assertEquals("defeating Goblin once", KilledStat.describe("mushoku_tensei:goblin", 1));
            assertEquals(
                    "defeating Goblin 3 times", KilledStat.describe("mushoku_tensei:goblin", 3));
            assertEquals("Defeat Goblin", KilledStat.brief("mushoku_tensei:goblin", 1));
            assertEquals("Defeat Goblin x10", KilledStat.brief("mushoku_tensei:goblin", 10));
        }
    }
}
