package com.equivalentaccess.features.rewards.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.rewards.data.models.RewardSetModel;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link RewardEntity}. */
class RewardEntityTest {
    /** Reads the text as a rewards file. */
    private static RewardSetEntity set(String text) {
        return RewardSetModel.fromJson(JsonParser.parseString(text).getAsJsonObject()).toEntity();
    }

    /** Cases for {@code reachedBy()}. */
    @Nested
    @DisplayName("Method reachedBy() behaves correctly")
    class ReachedByCalls {
        /** A reward can require saved data. */
        @Test
        void reachedByFollowsSavedData() {
            RewardSetEntity s =
                    set(
                            "{\"facts\":{\"water\":\"neoforge:attachments.\\\"m:magic\\\".proficiency.water\"},"
                                    + "\"rewards\":[{\"id\":\"w\",\"requires\":[{\"fact\":\"water\",\"min\":25,\"label\":\"Water\"}]}]}");
            RewardEntity m = s.rewards().get(0);
            assertTrue(m.readsPlayerData());
            FakeFactSource facts = new FakeFactSource();
            facts.numbers.put("water", 10.0);
            assertFalse(m.reachedBy(facts));
            facts.numbers.put("water", 30.0);
            assertTrue(m.reachedBy(facts));
        }

        /** Every condition must hold when statistic and requirements are mixed. */
        @Test
        void reachedByNeedsEveryCondition() {
            RewardSetEntity s =
                    set(
                            "{\"facts\":{\"water\":\"p\"},\"rewards\":[{\"id\":\"w\",\"stat\":\"coins\",\"coins\":100,"
                                    + "\"requires\":[{\"fact\":\"water\",\"min\":25}]}]}");
            FakeFactSource facts = new FakeFactSource();
            facts.numbers.put("water", 30.0);
            facts.stats.put("coins", 50L);
            assertFalse(s.rewards().get(0).reachedBy(facts));
            facts.stats.put("coins", 100L);
            assertTrue(s.rewards().get(0).reachedBy(facts));
        }

        /** A statistic reward never reads saved data. */
        @Test
        void reachedByReadsNoSavedDataForStatistics() {
            FakeFactSource facts = new FakeFactSource();
            facts.stats.put("coins", 500L);
            assertTrue(
                    set("{\"rewards\":[{\"id\":\"a\",\"coins\":100}]}")
                            .rewards()
                            .get(0)
                            .reachedBy(facts));
            assertEquals(0, facts.dataReads);
        }
    }
}
