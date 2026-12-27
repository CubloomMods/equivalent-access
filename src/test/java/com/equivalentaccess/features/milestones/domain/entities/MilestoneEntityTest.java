package com.equivalentaccess.features.milestones.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.milestones.data.models.MilestoneSetModel;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link MilestoneEntity}. */
class MilestoneEntityTest {
    /** Reads the text as a milestones file. */
    private static MilestoneSetEntity set(String text) {
        return MilestoneSetModel.fromJson(JsonParser.parseString(text).getAsJsonObject())
                .toEntity();
    }

    /** Cases for {@code reachedBy()}. */
    @Nested
    @DisplayName("Method reachedBy() behaves correctly")
    class ReachedByCalls {
        /** A milestone can require saved data. */
        @Test
        void reachedByFollowsSavedData() {
            MilestoneSetEntity s =
                    set(
                            "{\"facts\":{\"water\":\"neoforge:attachments.\\\"m:magic\\\".proficiency.water\"},"
                                    + "\"milestones\":[{\"id\":\"w\",\"requires\":[{\"fact\":\"water\",\"min\":25,\"label\":\"Water\"}]}]}");
            MilestoneEntity m = s.milestones().get(0);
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
            MilestoneSetEntity s =
                    set(
                            "{\"facts\":{\"water\":\"p\"},\"milestones\":[{\"id\":\"w\",\"stat\":\"coins\",\"coins\":100,"
                                    + "\"requires\":[{\"fact\":\"water\",\"min\":25}]}]}");
            FakeFactSource facts = new FakeFactSource();
            facts.numbers.put("water", 30.0);
            facts.stats.put("coins", 50L);
            assertFalse(s.milestones().get(0).reachedBy(facts));
            facts.stats.put("coins", 100L);
            assertTrue(s.milestones().get(0).reachedBy(facts));
        }

        /** A statistic milestone never reads saved data. */
        @Test
        void reachedByReadsNoSavedDataForStatistics() {
            FakeFactSource facts = new FakeFactSource();
            facts.stats.put("coins", 500L);
            assertTrue(
                    set("{\"milestones\":[{\"id\":\"a\",\"coins\":100}]}")
                            .milestones()
                            .get(0)
                            .reachedBy(facts));
            assertEquals(0, facts.dataReads);
        }
    }
}
