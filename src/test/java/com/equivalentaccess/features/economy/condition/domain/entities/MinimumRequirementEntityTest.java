package com.equivalentaccess.features.economy.condition.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.economy.condition.data.models.RequirementModel;
import com.equivalentaccess.features.economy.condition.domain.calculators.RequirementsCalculator;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link MinimumRequirementEntity}. */
class MinimumRequirementEntityTest {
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
        /** Every reason has a brief form for narrow places. */
        @Test
        void unmetGivesASentenceAndABriefForm() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"fact\": \"water\", \"min\": 25, \"label\": \"Water proficiency\", \"short\": \"Water\"}]}");
            assertEquals(
                    "Water 25",
                    RequirementsCalculator.firstUnmetBrief(reqs, new FakeFacts()).orElse(""));
            assertTrue(
                    RequirementsCalculator.firstUnmet(reqs, new FakeFacts())
                            .orElse("")
                            .startsWith("Needs Water proficiency 25"),
                    "the sentence stays available");
        }

        /** A numeric fact must reach its minimum. */
        @Test
        void unmetClearsExactlyAtTheMinimum() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"fact\": \"water\", \"min\": 25, \"label\": \"Water proficiency\"}]}");
            FakeFacts facts = new FakeFacts();
            facts.numbers.put("water", 12.4);
            assertEquals(
                    "Needs Water proficiency 25 (you have 12.4)",
                    RequirementsCalculator.firstUnmet(reqs, facts).orElse(""));
            facts.numbers.put("water", 25.0);
            assertEquals(
                    "",
                    RequirementsCalculator.firstUnmet(reqs, facts).orElse(""),
                    "exactly the minimum is enough");
        }

        /** Missing data counts as zero not as an error. */
        @Test
        void unmetCountsMissingDataAsZero() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"fact\": \"water\", \"min\": 25, \"label\": \"Water\"}]}");
            assertEquals(
                    "Needs Water 25 (you have 0)",
                    RequirementsCalculator.firstUnmet(reqs, new FakeFacts()).orElse(""));
        }
    }
}
