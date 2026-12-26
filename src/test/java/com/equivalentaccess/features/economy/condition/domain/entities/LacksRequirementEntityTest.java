package com.equivalentaccess.features.economy.condition.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.equivalentaccess.features.economy.condition.data.models.RequirementModel;
import com.equivalentaccess.features.economy.condition.domain.calculators.RequirementsCalculator;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link LacksRequirementEntity}. */
class LacksRequirementEntityTest {
    /** The data paths the test entries may name. */
    private static final Map<String, String> FACTS =
            Map.of("water", "a.b.water", "spells", "a.b.spells");

    /** The requirements of an entry written as JSON. */
    private static List<RequirementEntity> parse(String entry) {
        JsonObject json = JsonParser.parseString(entry).getAsJsonObject();
        return RequirementModel.fromEntry("test_entry", json, FACTS).stream()
                .map(RequirementModel::toEntity)
                .toList();
    }

    /** Cases for {@code unmet()}. */
    @Nested
    @DisplayName("Method unmet() behaves correctly")
    class UnmetCalls {
        /** Lacks blocks what the player already has. */
        @Test
        void unmetBlocksOnlyTheListedValue() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"lacks\": \"spells\", \"value\": \"a:x\", \"label\": \"Already learned\"}]}");
            FakeFacts facts = new FakeFacts();
            assertEquals("", RequirementsCalculator.firstUnmet(reqs, facts).orElse(""));
            facts.lists.put("spells", Set.of("a:y"));
            assertEquals(
                    "",
                    RequirementsCalculator.firstUnmet(reqs, facts).orElse(""),
                    "other values do not matter");
            facts.lists.put("spells", Set.of("a:x"));
            assertEquals(
                    "Already learned", RequirementsCalculator.firstUnmet(reqs, facts).orElse(""));
        }

        /** Lacks has a default reason and needs a declared fact. */
        @Test
        void unmetUsesADefaultReason() {
            var reqs = parse("{\"requires\": [{\"lacks\": \"spells\", \"value\": \"a:x\"}]}");
            FakeFacts facts = new FakeFacts();
            facts.lists.put("spells", Set.of("a:x"));
            assertEquals(
                    "Already owned", RequirementsCalculator.firstUnmet(reqs, facts).orElse(""));
            assertThrows(
                    IllegalArgumentException.class,
                    () -> parse("{\"requires\": [{\"lacks\": \"ghost\", \"value\": \"a:x\"}]}"));
        }
    }
}
