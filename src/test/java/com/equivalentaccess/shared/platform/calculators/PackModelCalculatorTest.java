package com.equivalentaccess.shared.platform.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Class PackModelCalculator behaves correctly */
class PackModelCalculatorTest {
    @Test
    void aStoryIdNamesAModelInTheItemsFolder() {
        assertEquals(
                Optional.of("item/keepsake/roxy_lessons"),
                PackModelCalculator.path("keepsake", "roxy_lessons"));
    }

    @Test
    void theColonOfACreatureIdBecomesAFolder() {
        assertEquals(
                Optional.of("item/summon_sigil/minecraft/zombie"),
                PackModelCalculator.path("summon_sigil", "minecraft:zombie"));
    }

    @Test
    void anIdThatCannotBeAPathHasNoModel() {
        assertEquals(Optional.empty(), PackModelCalculator.path("knowledge_scroll", "My Set"));
        assertEquals(Optional.empty(), PackModelCalculator.path("knowledge_scroll", ""));
    }
}
