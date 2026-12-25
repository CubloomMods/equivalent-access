package com.equivalentaccess.features.condition.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class KilledStatTest {
    @Test
    void onlyKilledStatsAreRecognised() {
        assertEquals(
                Optional.of("mushoku_tensei:goblin"),
                KilledStat.entity("killed:mushoku_tensei:goblin"));
        assertEquals(Optional.empty(), KilledStat.entity("emc"));
        assertEquals(Optional.empty(), KilledStat.entity("killed:"));
    }

    @Test
    void namesAreReadable() {
        assertEquals("Goblin", KilledStat.name("mushoku_tensei:goblin"));
        assertEquals("Terminate Boar", KilledStat.name("mushoku_tensei:terminate_boar"));
    }

    @Test
    void descriptionsFollowTheCount() {
        assertEquals("defeating Goblin once", KilledStat.describe("mushoku_tensei:goblin", 1));
        assertEquals("defeating Goblin 3 times", KilledStat.describe("mushoku_tensei:goblin", 3));
        assertEquals("Defeat Goblin", KilledStat.brief("mushoku_tensei:goblin", 1));
        assertEquals("Defeat Goblin x10", KilledStat.brief("mushoku_tensei:goblin", 10));
    }
}
