package com.equivalentaccess.features.economy.condition.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.condition.data.models.RequirementModel;
import com.equivalentaccess.features.economy.condition.domain.calculators.RequirementsCalculator;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link StatRequirementEntity}. */
class StatRequirementEntityTest {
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
        /** The older unlock field still means a stat requirement. */
        @Test
        void unmetClearsWhenTheStatisticReachesTheValue() {
            var reqs = parse("{\"unlock\": {\"stat\": \"income\", \"value\": 100}}");
            FakeFacts facts = new FakeFacts();
            facts.stats.put("income", 99L);
            assertEquals(
                    "Reach 100 income to unlock",
                    RequirementsCalculator.firstUnmet(reqs, facts).orElse(""));
            facts.stats.put("income", 100L);
            assertEquals("", RequirementsCalculator.firstUnmet(reqs, facts).orElse(""));
        }
    }
}
