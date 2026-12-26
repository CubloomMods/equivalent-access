package com.equivalentaccess.features.economy.condition.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.economy.condition.domain.calculators.RequirementsCalculator;
import com.equivalentaccess.features.economy.condition.domain.entities.FakeFacts;
import com.equivalentaccess.features.economy.condition.domain.entities.RequirementEntity;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link RequirementModel}. */
class RequirementModelTest {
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

    /** Cases for {@code fromEntry()}. */
    @Nested
    @DisplayName("Method fromEntry() behaves correctly")
    class FromEntryCalls {
        /** The brief name defaults to the first word of the label. */
        @Test
        void fromEntryDefaultsTheBriefNameToTheFirstWord() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"fact\": \"water\", \"min\": 25, \"label\": \"Water proficiency\"}]}");
            assertEquals(
                    "Water 25",
                    RequirementsCalculator.firstUnmetBrief(reqs, new FakeFacts()).orElse(""));
        }

        /** Below on an undeclared fact is rejected at load time. */
        @Test
        void fromEntryRefusesABoundOnAnUndeclaredFact() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> parse("{\"requires\": [{\"fact\": \"ghost\", \"below\": 3}]}"));
        }

        /** An undeclared fact is rejected at load time and names the entry. */
        @Test
        void fromEntryNamesTheEntryWithAnUndeclaredFact() {
            var error =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> parse("{\"requires\": [{\"fact\": \"ghost\", \"min\": 1}]}"));
            assertTrue(
                    error.getMessage().contains("test_entry")
                            && error.getMessage().contains("ghost"));
        }

        /** A requirement without a kind is rejected. */
        @Test
        void fromEntryRefusesAConditionWithoutAKind() {
            assertThrows(
                    IllegalArgumentException.class, () -> parse("{\"requires\": [{\"min\": 5}]}"));
        }
    }
}
