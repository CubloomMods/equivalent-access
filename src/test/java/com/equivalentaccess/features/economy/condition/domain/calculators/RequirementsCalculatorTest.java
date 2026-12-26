package com.equivalentaccess.features.economy.condition.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.economy.condition.data.models.RequirementModel;
import com.equivalentaccess.features.economy.condition.domain.entities.FakeFacts;
import com.equivalentaccess.features.economy.condition.domain.entities.RequirementEntity;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link RequirementsCalculator}. */
class RequirementsCalculatorTest {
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

    /** Cases for {@code firstUnmet()}. */
    @Nested
    @DisplayName("Method firstUnmet() behaves correctly")
    class FirstUnmetCalls {
        /** An entry without conditions is always available. */
        @Test
        void firstUnmetIsEmptyWithoutConditions() {
            assertEquals(
                    "", RequirementsCalculator.firstUnmet(parse("{}"), new FakeFacts()).orElse(""));
        }

        /** The first unmet requirement is reported. */
        @Test
        void firstUnmetReportsTheFirstInOrder() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"fact\": \"water\", \"min\": 25, \"label\": \"Water\"}, {\"stat\": \"income\", \"min\": 100}]}");
            FakeFacts facts = new FakeFacts();
            facts.numbers.put("water", 30.0);
            assertEquals(
                    "Reach 100 income to unlock",
                    RequirementsCalculator.firstUnmet(reqs, facts).orElse(""));
            facts.numbers.put("water", 3.0);
            assertTrue(
                    RequirementsCalculator.firstUnmet(reqs, facts)
                            .orElse("")
                            .startsWith("Needs Water 25"));
        }
    }

    /** Cases for {@code firstUnmetBrief()}. */
    @Nested
    @DisplayName("Method firstUnmetBrief() behaves correctly")
    class FirstUnmetBriefCalls {
        /** A met requirement has no brief reason. */
        @Test
        void firstUnmetBriefIsEmptyWithoutConditions() {
            assertEquals(
                    "",
                    RequirementsCalculator.firstUnmetBrief(parse("{}"), new FakeFacts())
                            .orElse(""));
        }

        /** Stat and lacks brief forms. */
        @Test
        void firstUnmetBriefShortensStatAndLacksReasons() {
            FakeFacts facts = new FakeFacts();
            assertEquals(
                    "100 income",
                    RequirementsCalculator.firstUnmetBrief(
                                    parse("{\"unlock\": {\"stat\": \"income\", \"value\": 100}}"),
                                    facts)
                            .orElse(""));
            facts.lists.put("spells", Set.of("a:x"));
            assertEquals(
                    "Already learned",
                    RequirementsCalculator.firstUnmetBrief(
                                    parse(
                                            "{\"requires\": [{\"lacks\": \"spells\", \"value\": \"a:x\", \"label\": \"Already learned\"}]}"),
                                    facts)
                            .orElse(""));
        }
    }

    /** Cases for {@code isOwned()}. */
    @Nested
    @DisplayName("Method isOwned() behaves correctly")
    class IsOwnedCalls {
        /** Is owned only reacts to lacks. */
        @Test
        void isOwnedIgnoresOtherUnmetRequirements() {
            var reqs =
                    parse(
                            "{\"requires\": [{\"fact\": \"water\", \"min\": 99, \"label\": \"Water\"}, {\"lacks\": \"spells\", \"value\": \"a:x\"}]}");
            FakeFacts facts = new FakeFacts();
            assertFalse(
                    RequirementsCalculator.isOwned(reqs, facts),
                    "a missing prerequisite is a lock, not ownership");
            facts.lists.put("spells", Set.of("a:x"));
            assertTrue(RequirementsCalculator.isOwned(reqs, facts));
        }
    }
}
