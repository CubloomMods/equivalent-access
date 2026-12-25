package com.equivalentaccess.features.milestone.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.MilestoneConstants;
import com.equivalentaccess.features.condition.domain.FactSource;
import com.equivalentaccess.features.condition.domain.StatRequirement;
import com.equivalentaccess.features.milestone.data.MilestoneSetModel;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MilestoneTest {
    /**
     * A player whose numbers and statistics are whatever the test says; counts how often saved data
     * was read.
     */
    static final class Facts implements FactSource {
        final Map<String, Double> numbers = new HashMap<>();
        final Map<String, Long> stats = new HashMap<>();
        final Map<String, Set<String>> lists = new HashMap<>();
        int dataReads;

        @Override
        public OptionalDouble number(String id) {
            dataReads++;
            return numbers.containsKey(id)
                    ? OptionalDouble.of(numbers.get(id))
                    : OptionalDouble.empty();
        }

        @Override
        public Set<String> values(String id) {
            dataReads++;
            return lists.getOrDefault(id, Set.of());
        }

        @Override
        public BigInteger stat(String stat) {
            return BigInteger.valueOf(stats.getOrDefault(stat, 0L));
        }

        @Override
        public String describeStat(String stat, long value) {
            return stat + " " + value;
        }

        @Override
        public String describeStatBrief(String stat, long value) {
            return stat + " " + value;
        }
    }

    private static JsonObject json(String text) {
        return JsonParser.parseString(text).getAsJsonObject();
    }

    private static MilestoneSet set(String text) {
        return MilestoneSetModel.fromJson(json(text)).toEntity();
    }

    @Test
    void theStatisticFormStillMeansAStatisticThreshold() {
        Milestone m =
                set("{\"milestones\":[{\"id\":\"a\",\"stat\":\"income\",\"emc\":100,\"commands\":[\"say hi\"],\"message\":\"hello\",\"knowledge\":\"k\"}]}")
                        .milestones()
                        .get(0);
        assertEquals(List.of(new StatRequirement("income", 100)), m.requires());
        assertEquals(List.of("say hi"), m.commands());
        assertEquals(java.util.Optional.of("hello"), m.message());
        assertEquals(java.util.Optional.of("k"), m.knowledgeSet());
        assertFalse(m.readsPlayerData());
    }

    @Test
    void theStatisticDefaultsToEmc() {
        Milestone m = set("{\"milestones\":[{\"id\":\"a\",\"emc\":5}]}").milestones().get(0);
        assertEquals(new StatRequirement("emc", 5), m.requires().get(0));
    }

    @Test
    void aMilestoneCanRequireSavedData() {
        MilestoneSet s =
                set(
                        "{\"facts\":{\"water\":\"neoforge:attachments.\\\"m:magic\\\".proficiency.water\"},"
                                + "\"milestones\":[{\"id\":\"w\",\"requires\":[{\"fact\":\"water\",\"min\":25,\"label\":\"Water\"}]}]}");
        Milestone m = s.milestones().get(0);
        assertTrue(m.readsPlayerData());
        Facts facts = new Facts();
        facts.numbers.put("water", 10.0);
        assertFalse(m.reachedBy(facts));
        facts.numbers.put("water", 30.0);
        assertTrue(m.reachedBy(facts));
    }

    @Test
    void everyConditionMustHoldWhenStatisticAndRequirementsAreMixed() {
        MilestoneSet s =
                set(
                        "{\"facts\":{\"water\":\"p\"},\"milestones\":[{\"id\":\"w\",\"stat\":\"emc\",\"emc\":100,"
                                + "\"requires\":[{\"fact\":\"water\",\"min\":25}]}]}");
        Facts facts = new Facts();
        facts.numbers.put("water", 30.0);
        facts.stats.put("emc", 50L);
        assertFalse(s.milestones().get(0).reachedBy(facts));
        facts.stats.put("emc", 100L);
        assertTrue(s.milestones().get(0).reachedBy(facts));
    }

    @Test
    void aStatisticMilestoneNeverReadsSavedData() {
        Facts facts = new Facts();
        facts.stats.put("emc", 500L);
        assertTrue(
                set("{\"milestones\":[{\"id\":\"a\",\"emc\":100}]}")
                        .milestones()
                        .get(0)
                        .reachedBy(facts));
        assertEquals(0, facts.dataReads);
    }

    @Test
    void aMilestoneWithoutAnyConditionIsRefused() {
        assertThrows(
                IllegalArgumentException.class, () -> set("{\"milestones\":[{\"id\":\"a\"}]}"));
    }

    @Test
    void aStatisticNameWithoutItsThresholdIsRefused() {
        assertThrows(
                IllegalArgumentException.class,
                () -> set("{\"milestones\":[{\"id\":\"a\",\"stat\":\"income\"}]}"));
    }

    @Test
    void aRequirementOnAnUndeclaredFactIsRefused() {
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        set(
                                "{\"milestones\":[{\"id\":\"a\",\"requires\":[{\"fact\":\"ghost\",\"min\":1}]}]}"));
    }

    @Test
    void anEmptyOrSampleFileParsesToNothing() {
        assertTrue(MilestoneSetModel.fromJson(new JsonObject()).toEntity().milestones().isEmpty());
        assertTrue(set(MilestoneConstants.SAMPLE).milestones().isEmpty());
    }

    @Test
    void passesLookOnlyAtTheKindOfMilestoneTheyCheckAndSkipReachedOnes() {
        MilestoneSet s =
                set(
                        "{\"facts\":{\"w\":\"p\"},\"milestones\":["
                                + "{\"id\":\"stat\",\"emc\":1},{\"id\":\"data\",\"requires\":[{\"fact\":\"w\",\"min\":1}]},{\"id\":\"done\",\"emc\":2}]}");
        assertEquals(
                List.of("stat", "done"),
                s.pending(Set.of(), true, false).stream().map(Milestone::id).toList());
        assertEquals(
                List.of("data"),
                s.pending(Set.of(), false, true).stream().map(Milestone::id).toList());
        assertEquals(
                List.of("stat", "data"),
                s.pending(Set.of("done"), true, true).stream().map(Milestone::id).toList());
        assertTrue(s.pending(Set.of("stat", "data", "done"), true, true).isEmpty());
        assertTrue(s.pending(Set.of(), false, false).isEmpty());
    }

    @Test
    void theFactsAreSharedByEveryMilestoneOfTheFile() {
        MilestoneSet s = set("{\"facts\":{\"a\":\"x\",\"b\":\"y\"},\"milestones\":[]}");
        assertEquals(Map.of("a", "x", "b", "y"), s.facts());
        assertInstanceOf(Map.class, s.facts());
    }
}
