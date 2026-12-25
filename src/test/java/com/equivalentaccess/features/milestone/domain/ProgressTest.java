package com.equivalentaccess.features.milestone.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.condition.domain.BelowRequirement;
import com.equivalentaccess.features.condition.domain.KnownRequirement;
import com.equivalentaccess.features.condition.domain.MinimumRequirement;
import com.equivalentaccess.features.condition.domain.Requirement;
import com.equivalentaccess.features.condition.domain.StatRequirement;
import com.equivalentaccess.features.milestone.data.MilestoneSetModel;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProgressTest {
    private static MilestoneTest.Facts facts() {
        return new MilestoneTest.Facts();
    }

    @Test
    void aNumericFactCountsUpToItsThreshold() {
        var f = facts();
        f.numbers.put("touki", 12.7);
        var requires =
                List.<Requirement>of(new MinimumRequirement("touki", 50, "Conditioning", "Cond"));
        assertEquals(new Progress(12, 50), Progress.of(requires, f));
        assertEquals(50, Progress.maxOf(requires));
    }

    @Test
    void progressNeverPassesTheEnd() {
        var f = facts();
        f.numbers.put("touki", 999.0);
        assertEquals(
                new Progress(50, 50),
                Progress.of(List.of(new MinimumRequirement("touki", 50, "x", "x")), f));
    }

    @Test
    void missingDataIsZero() {
        assertEquals(
                new Progress(0, 50),
                Progress.of(List.of(new MinimumRequirement("touki", 50, "x", "x")), facts()));
    }

    @Test
    void aStatisticCountsToo() {
        var f = facts();
        f.stats.put("generators", 3L);
        assertEquals(
                new Progress(3, 10),
                Progress.of(List.of(new StatRequirement("generators", 10)), f));
        f.stats.put("emc", 5_000_000_000L);
        assertEquals(
                new Progress(2_500, 2_500),
                Progress.of(List.of(new StatRequirement("emc", 2_500)), f));
    }

    @Test
    void aFractionalThresholdRoundsTheBarUp() {
        assertEquals(26, Progress.maxOf(List.of(new MinimumRequirement("x", 25.5, "x", "x"))));
    }

    @Test
    void aListFactCountsTheEntriesThatArePresent() {
        var f = facts();
        f.lists.put("spells", java.util.Set.of("a", "b", "z"));
        var known = new KnownRequirement("spells", 3, List.of("a", "b", "c"), "spells", "Know 3");
        assertEquals(new Progress(2, 3), Progress.of(List.of(known), f));
    }

    @Test
    void aConditionThatIsNotACountIsZeroOrOneOfOne() {
        var f = facts();
        var below = List.<Requirement>of(new BelowRequirement("x", 5, "too much", "much"));
        assertEquals(new Progress(1, 1), Progress.of(below, f));
        f.numbers.put("x", 9.0);
        assertEquals(new Progress(0, 1), Progress.of(below, f));
    }

    @Test
    void noConditionsIsAnEmptyBar() {
        assertEquals(new Progress(0, 1), Progress.of(List.of(), facts()));
    }

    @Test
    void ofSeveralWaysTheFurthestOneShows() {
        assertEquals(
                new Progress(30, 40),
                Progress.best(
                        List.of(new Progress(5, 40), new Progress(30, 40), new Progress(10, 40))));
        assertEquals(new Progress(0, 1), Progress.best(List.of()));
    }

    @Test
    void aTieKeepsTheFirst() {
        assertEquals(
                new Progress(1, 2), Progress.best(List.of(new Progress(1, 2), new Progress(2, 4))));
    }

    @Test
    void aMilestoneReportsItsOwnProgressAndItsTask() {
        var set =
                MilestoneSetModel.fromJson(
                                com.google.gson.JsonParser.parseString(
                                                "{\"facts\":{\"t\":\"p\"},\"milestones\":[{\"id\":\"a\",\"task\":\"6826e4e7503929f0\",\"requires\":[{\"fact\":\"t\",\"min\":50}]},"
                                                        + "{\"id\":\"b\",\"requires\":[{\"fact\":\"t\",\"min\":10}]}]}")
                                        .getAsJsonObject())
                        .toEntity();
        assertEquals(java.util.Optional.of("6826E4E7503929F0"), set.milestones().get(0).task());
        assertEquals(java.util.Optional.empty(), set.milestones().get(1).task());
        assertEquals(
                List.of("a"), set.forTask("6826E4E7503929F0").stream().map(Milestone::id).toList());
        assertEquals(
                List.of("a"), set.forTask("6826e4e7503929f0").stream().map(Milestone::id).toList());
        assertEquals(List.of(), set.forTask("0000000000000000"));
        var f = facts();
        f.numbers.put("t", 20.0);
        assertEquals(new Progress(20, 50), set.milestones().get(0).progress(f));
    }
}
