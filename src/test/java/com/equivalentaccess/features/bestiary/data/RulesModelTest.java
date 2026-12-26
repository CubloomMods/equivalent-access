package com.equivalentaccess.features.bestiary.data;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.BestiaryConstants;
import com.equivalentaccess.features.bestiary.domain.BestiaryRules;
import com.equivalentaccess.features.bestiary.domain.Milestone;
import com.google.gson.JsonParser;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link RulesModel}. */
class RulesModelTest {
    /** Reads the text as the shared rules file. */
    private static RulesModel parse(String json) {
        return RulesModel.fromJson(JsonParser.parseString(json).getAsJsonObject());
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** The written sample changes nothing. */
        @Test
        void fromJsonReadsTheSampleAsTheDefaults() {
            RulesModel sample = parse(BestiaryConstants.SAMPLE_RULES);

            assertEquals(List.of(), sample.problems());
            assertEquals(BestiaryRules.DEFAULT.killsToUnlock(), sample.rules().killsToUnlock());
            assertEquals(BestiaryRules.DEFAULT.emptyPrice(), sample.rules().emptyPrice());
            assertEquals(
                    BestiaryRules.DEFAULT.moddedBossMinimum(), sample.rules().moddedBossMinimum());
        }

        /** Notices are on unless the pack says otherwise. */
        @Test
        void fromJsonReadsNotices() {
            assertEquals(true, parse("{}").rules().notices());
            assertEquals(false, parse("{\"notices\": false}").rules().notices());
        }

        /** One bad milestone costs only itself. */
        @Test
        void fromJsonLeavesOutAWrongMilestone() {
            RulesModel read =
                    parse(
                            "{\"milestones\": [{\"kills\": 5, \"name\": \"a\", \"coins\": 7},"
                                    + " {\"kills\": 0, \"name\": \"b\"},"
                                    + " {\"kills\": 3, \"name\": \"c\", \"discount\": 100}]}");

            assertEquals(2, read.problems().size());
            assertEquals(1, read.rules().milestones().size());
            assertEquals(7, read.rules().milestones().get(0).coins());
        }

        /** A milestone without a name is left out, and the others stay. */
        @Test
        void fromJsonLeavesOutANamelessMilestone() {
            RulesModel read =
                    parse(
                            "{\"milestones\": [{\"kills\": 5}, {\"kills\": 6, \"name\": \" \"},"
                                    + " {\"kills\": 7, \"name\": \"a\"}]}");

            assertEquals(2, read.problems().size());
            assertEquals(List.of(Milestone.of(7, "a", 0)), read.rules().milestones());
        }

        /** Repeats are refused, and a list with nothing usable changes nothing. */
        @Test
        void fromJsonRefusesRepeatsAndKeepsTheDefaultsForAUselessList() {
            RulesModel repeated =
                    parse(
                            "{\"milestones\": [{\"kills\": 5, \"name\": \"a\"},"
                                    + " {\"kills\": 5, \"name\": \"b\"},"
                                    + " {\"kills\": 9, \"name\": \"a\"}]}");
            RulesModel useless = parse("{\"milestones\": [{\"kils\": 5}]}");

            assertEquals(1, repeated.rules().milestones().size());
            assertEquals(2, repeated.problems().size());
            assertEquals(BestiaryRules.DEFAULT.milestones(), useless.rules().milestones());
        }

        /** A wrong number keeps the default. */
        @Test
        void fromJsonKeepsTheDefaultForAWrongSetting() {
            RulesModel read = parse("{\"killsToUnlock\": 0, \"mods\": {\"m\": 3}, \"oops\": 1}");

            assertEquals(3, read.problems().size());
            assertEquals(10, read.rules().killsToUnlock());
        }
    }
}
