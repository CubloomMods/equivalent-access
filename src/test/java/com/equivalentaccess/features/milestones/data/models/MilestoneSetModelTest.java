package com.equivalentaccess.features.milestones.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.condition.domain.entities.StatRequirementEntity;
import com.equivalentaccess.features.milestones.domain.entities.MilestoneEntity;
import com.equivalentaccess.features.milestones.domain.entities.MilestoneSetEntity;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link MilestoneSetModel}. */
class MilestoneSetModelTest {
    /** Reads the text as a milestones file. */
    private static MilestoneSetEntity set(String text) {
        return MilestoneSetModel.fromJson(JsonParser.parseString(text).getAsJsonObject())
                .toEntity();
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJsonCalls {
        /** The statistic form still means a statistic threshold. */
        @Test
        void fromJsonReadsTheStatisticForm() {
            MilestoneEntity m =
                    set("{\"milestones\":[{\"id\":\"a\",\"stat\":\"income\",\"coins\":100,\"commands\":[\"say hi\"],\"message\":\"hello\",\"knowledge\":\"k\"}]}")
                            .milestones()
                            .get(0);
            assertEquals(List.of(new StatRequirementEntity("income", 100)), m.requires());
            assertEquals(List.of("say hi"), m.commands());
            assertEquals(java.util.Optional.of("hello"), m.message());
            assertEquals(java.util.Optional.of("k"), m.knowledgeSet());
            assertFalse(m.readsPlayerData());
        }

        /** The statistic defaults to coins. */
        @Test
        void fromJsonDefaultsTheStatisticToCoins() {
            MilestoneEntity m =
                    set("{\"milestones\":[{\"id\":\"a\",\"coins\":5}]}").milestones().get(0);
            assertEquals(new StatRequirementEntity("coins", 5), m.requires().get(0));
        }

        /** A milestone without any condition is refused. */
        @Test
        void fromJsonRefusesAMilestoneWithoutConditions() {
            assertThrows(
                    IllegalArgumentException.class, () -> set("{\"milestones\":[{\"id\":\"a\"}]}"));
        }

        /** A statistic name without its threshold is refused. */
        @Test
        void fromJsonRefusesAStatisticWithoutAThreshold() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> set("{\"milestones\":[{\"id\":\"a\",\"stat\":\"income\"}]}"));
        }

        /** A requirement on an undeclared fact is refused. */
        @Test
        void fromJsonRefusesAnUndeclaredFact() {
            assertThrows(
                    IllegalArgumentException.class,
                    () ->
                            set(
                                    "{\"milestones\":[{\"id\":\"a\",\"requires\":[{\"fact\":\"ghost\",\"min\":1}]}]}"));
        }

        /** An empty or sample file parses to nothing. */
        @Test
        void fromJsonReadsTheSampleAsNoMilestones() {
            assertTrue(
                    MilestoneSetModel.fromJson(new JsonObject()).toEntity().milestones().isEmpty());
            assertTrue(set(Constants.Milestone.SAMPLE).milestones().isEmpty());
        }

        /** The facts are shared by every milestone of the file. */
        @Test
        void fromJsonKeepsTheFactsOfTheFile() {
            MilestoneSetEntity s = set("{\"facts\":{\"a\":\"x\",\"b\":\"y\"},\"milestones\":[]}");
            assertEquals(Map.of("a", "x", "b", "y"), s.facts());
            assertInstanceOf(Map.class, s.facts());
        }
    }
}
