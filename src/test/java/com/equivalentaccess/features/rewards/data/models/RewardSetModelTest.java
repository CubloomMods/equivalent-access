package com.equivalentaccess.features.rewards.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.economy.domain.entities.StatRequirementEntity;
import com.equivalentaccess.features.rewards.domain.entities.RewardEntity;
import com.equivalentaccess.features.rewards.domain.entities.RewardSetEntity;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link RewardSetModel}. */
class RewardSetModelTest {
    /** Reads the text as a rewards file. */
    private static RewardSetEntity set(String text) {
        return RewardSetModel.fromJson(JsonParser.parseString(text).getAsJsonObject()).toEntity();
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJsonCalls {
        /** The statistic form still means a statistic threshold. */
        @Test
        void fromJsonReadsTheStatisticForm() {
            RewardEntity m =
                    set("{\"rewards\":[{\"id\":\"a\",\"stat\":\"income\",\"coins\":100,\"commands\":[\"say hi\"],\"message\":\"hello\",\"knowledge\":\"k\"}]}")
                            .rewards()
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
            RewardEntity m = set("{\"rewards\":[{\"id\":\"a\",\"coins\":5}]}").rewards().get(0);
            assertEquals(new StatRequirementEntity("coins", 5), m.requires().get(0));
        }

        /** A reward without any condition is refused. */
        @Test
        void fromJsonRefusesARewardWithoutConditions() {
            assertThrows(
                    IllegalArgumentException.class, () -> set("{\"rewards\":[{\"id\":\"a\"}]}"));
        }

        /** A statistic name without its threshold is refused. */
        @Test
        void fromJsonRefusesAStatisticWithoutAThreshold() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> set("{\"rewards\":[{\"id\":\"a\",\"stat\":\"income\"}]}"));
        }

        /** A requirement on an undeclared fact is refused. */
        @Test
        void fromJsonRefusesAnUndeclaredFact() {
            assertThrows(
                    IllegalArgumentException.class,
                    () ->
                            set(
                                    "{\"rewards\":[{\"id\":\"a\",\"requires\":[{\"fact\":\"ghost\",\"min\":1}]}]}"));
        }

        /** An empty file parses to nothing. */
        @Test
        void fromJsonOfNothingHasNoRewards() {
            assertTrue(RewardSetModel.fromJson(new JsonObject()).toEntity().rewards().isEmpty());
        }

        /** What a new config folder gets must load. */
        @Test
        void fromJsonReadsTheShippedExample() throws Exception {
            String example =
                    com.equivalentaccess.shared.config.datasources.ExampleFilesDataSource
                            .withShipped(
                                    Map.of(),
                                    com.equivalentaccess.core.constants.Constants.Config
                                            .SHIPPED_EXAMPLES_ROOT,
                                    java.util.List.of("rewards.json"))
                            .get("rewards.json");

            assertEquals(3, set(example).rewards().size());
        }

        /** The facts are shared by every reward of the file. */
        @Test
        void fromJsonKeepsTheFactsOfTheFile() {
            RewardSetEntity s = set("{\"facts\":{\"a\":\"x\",\"b\":\"y\"},\"rewards\":[]}");
            assertEquals(Map.of("a", "x", "b", "y"), s.facts());
            assertInstanceOf(Map.class, s.facts());
        }
    }
}
