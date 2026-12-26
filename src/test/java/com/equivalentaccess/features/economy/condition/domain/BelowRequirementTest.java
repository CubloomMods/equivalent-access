package com.equivalentaccess.features.economy.condition.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.economy.condition.data.RequirementModel;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link BelowRequirement}. */
class BelowRequirementTest {
    /** The data paths the test entries may name. */
    private static final Map<String, String> FACTS =
            Map.of("water", "a.b.water", "spells", "a.b.spells");

    /** The requirements of an entry written as JSON. */
    private static List<Requirement> parse(String entry) {
        JsonObject json = JsonParser.parseString(entry).getAsJsonObject();
        return RequirementModel.fromEntry("test_entry", json, FACTS).stream()
                .map(RequirementModel::toEntity)
                .toList();
    }

    /** Cases for {@code unmet()}. */
    @Nested
    @DisplayName("Method unmet() behaves correctly")
    class UnmetCalls {
        /** Below is met while the value is under the bound and missing data counts as zero. */
        @Test
        void unmetBlocksOnlyFromTheBoundUpwards() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"fact\": \"water\", \"below\": 40, \"label\": \"Already studied\", \"short\": \"Studied\"}]}");
            var facts = new FakeFacts();
            assertEquals(
                    "",
                    Requirements.firstUnmet(reqs, facts).orElse(""),
                    "no data yet is 0, which is below 40");
            facts.numbers.put("water", 39.99);
            assertEquals("", Requirements.firstUnmet(reqs, facts).orElse(""));
            facts.numbers.put("water", 40.0);
            assertEquals("Already studied", Requirements.firstUnmet(reqs, facts).orElse(""));
            assertEquals("Studied", Requirements.firstUnmetBrief(reqs, facts).orElse(""));
            facts.numbers.put("water", 90.0);
            assertEquals("Already studied", Requirements.firstUnmet(reqs, facts).orElse(""));
        }

        /** A window is one minimum and one below. */
        @Test
        void unmetTogetherWithAMinimumMakesAWindow() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"fact\": \"water\", \"min\": 10, \"label\": \"Elementary study\"},"
                                    + "{\"fact\": \"water\", \"below\": 40, \"label\": \"Already studied\"}]}");
            var facts = new FakeFacts();
            facts.numbers.put("water", 5.0);
            assertTrue(
                    Requirements.firstUnmet(reqs, facts)
                            .orElse("")
                            .startsWith("Needs Elementary study 10"));
            facts.numbers.put("water", 28.0);
            assertEquals("", Requirements.firstUnmet(reqs, facts).orElse(""));
            facts.numbers.put("water", 40.0);
            assertEquals("Already studied", Requirements.firstUnmet(reqs, facts).orElse(""));
        }
    }
}
