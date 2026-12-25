package com.equivalentaccess.features.condition.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.condition.data.RequirementModel;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RequirementsTest {
    /** A player whose data is whatever the test says. */
    static final class FakeFacts implements FactSource {
        final Map<String, Double> numbers = new HashMap<>();
        final Map<String, Set<String>> lists = new HashMap<>();
        final Map<String, Long> stats = new HashMap<>();

        @Override
        public OptionalDouble number(String id) {
            return numbers.containsKey(id)
                    ? OptionalDouble.of(numbers.get(id))
                    : OptionalDouble.empty();
        }

        @Override
        public Set<String> values(String id) {
            return lists.getOrDefault(id, Set.of());
        }

        @Override
        public BigInteger stat(String stat) {
            return BigInteger.valueOf(stats.getOrDefault(stat, 0L));
        }

        @Override
        public String describeStat(String stat, long value) {
            return value + " " + stat;
        }

        @Override
        public String describeStatBrief(String stat, long value) {
            return value + " " + stat;
        }
    }

    static JsonObject json(String text) {
        return JsonParser.parseString(text).getAsJsonObject();
    }

    static final Map<String, String> FACTS = Map.of("water", "a.b.water", "spells", "a.b.spells");

    static List<Requirement> parse(String entry) {
        return RequirementModel.fromEntry("test_entry", json(entry), FACTS).stream()
                .map(RequirementModel::toEntity)
                .toList();
    }

    @Test
    void belowIsMetWhileTheValueIsUnderTheBoundAndMissingDataCountsAsZero() {
        var reqs =
                parse(
                        "{\"requires\": [{\"fact\": \"water\", \"below\": 40, \"label\": \"Already studied\", \"short\": \"Studied\"}]}");
        var facts = new FakeFacts();
        assertEquals(
                "", Requirements.firstUnmet(reqs, facts), "no data yet is 0, which is below 40");
        facts.numbers.put("water", 39.99);
        assertEquals("", Requirements.firstUnmet(reqs, facts));
        facts.numbers.put("water", 40.0);
        assertEquals("Already studied", Requirements.firstUnmet(reqs, facts));
        assertEquals("Studied", Requirements.firstUnmetBrief(reqs, facts));
        facts.numbers.put("water", 90.0);
        assertEquals("Already studied", Requirements.firstUnmet(reqs, facts));
    }

    @Test
    void aWindowIsOneMinimumAndOneBelow() {
        var reqs =
                parse(
                        "{\"requires\": [{\"fact\": \"water\", \"min\": 10, \"label\": \"Elementary study\"},"
                                + "{\"fact\": \"water\", \"below\": 40, \"label\": \"Already studied\"}]}");
        var facts = new FakeFacts();
        facts.numbers.put("water", 5.0);
        assertTrue(Requirements.firstUnmet(reqs, facts).startsWith("Needs Elementary study 10"));
        facts.numbers.put("water", 28.0);
        assertEquals("", Requirements.firstUnmet(reqs, facts));
        facts.numbers.put("water", 40.0);
        assertEquals("Already studied", Requirements.firstUnmet(reqs, facts));
    }

    @Test
    void belowOnAnUndeclaredFactIsRejectedAtLoadTime() {
        assertThrows(
                IllegalArgumentException.class,
                () -> parse("{\"requires\": [{\"fact\": \"ghost\", \"below\": 3}]}"));
    }

    @Test
    void anEntryWithoutConditionsIsAlwaysAvailable() {
        assertEquals("", Requirements.firstUnmet(parse("{}"), new FakeFacts()));
    }

    @Test
    void everyReasonHasABriefFormForNarrowPlaces() {
        var reqs =
                parse(
                        "{\"requires\": [{\"fact\": \"water\", \"min\": 25, \"label\": \"Water proficiency\", \"short\": \"Water\"}]}");
        assertEquals("Water 25", Requirements.firstUnmetBrief(reqs, new FakeFacts()));
        assertTrue(
                Requirements.firstUnmet(reqs, new FakeFacts())
                        .startsWith("Needs Water proficiency 25"),
                "the sentence stays available");
    }

    @Test
    void theBriefNameDefaultsToTheFirstWordOfTheLabel() {
        var reqs =
                parse(
                        "{\"requires\": [{\"fact\": \"water\", \"min\": 25, \"label\": \"Water proficiency\"}]}");
        assertEquals("Water 25", Requirements.firstUnmetBrief(reqs, new FakeFacts()));
    }

    @Test
    void knownHasAnExplicitOrADefaultBriefForm() {
        var explicit =
                parse(
                        "{\"requires\": [{\"known\": \"spells\", \"count\": 2, \"of\": [\"a:x\", \"a:y\"], \"label\": \"Elementary Water spells\", \"short\": \"Know 2 Elem.\"}]}");
        assertEquals("Know 2 Elem.", Requirements.firstUnmetBrief(explicit, new FakeFacts()));
        var implicit =
                parse(
                        "{\"requires\": [{\"known\": \"spells\", \"count\": 3, \"of\": [\"a:x\", \"a:y\"], \"label\": \"spells\"}]}");
        assertEquals(
                "Know 2",
                Requirements.firstUnmetBrief(implicit, new FakeFacts()),
                "never asks for more than exists, even in brief");
    }

    @Test
    void aMetRequirementHasNoBriefReason() {
        assertEquals("", Requirements.firstUnmetBrief(parse("{}"), new FakeFacts()));
    }

    @Test
    void statAndLacksBriefForms() {
        FakeFacts facts = new FakeFacts();
        assertEquals(
                "100 income",
                Requirements.firstUnmetBrief(
                        parse("{\"unlock\": {\"stat\": \"income\", \"value\": 100}}"), facts));
        facts.lists.put("spells", Set.of("a:x"));
        assertEquals(
                "Already learned",
                Requirements.firstUnmetBrief(
                        parse(
                                "{\"requires\": [{\"lacks\": \"spells\", \"value\": \"a:x\", \"label\": \"Already learned\"}]}"),
                        facts));
    }

    @Test
    void theOlderUnlockFieldStillMeansAStatRequirement() {
        var reqs = parse("{\"unlock\": {\"stat\": \"income\", \"value\": 100}}");
        FakeFacts facts = new FakeFacts();
        facts.stats.put("income", 99L);
        assertEquals("Reach 100 income to unlock", Requirements.firstUnmet(reqs, facts));
        facts.stats.put("income", 100L);
        assertEquals("", Requirements.firstUnmet(reqs, facts));
    }

    @Test
    void aNumericFactMustReachItsMinimum() {
        var reqs =
                parse(
                        "{\"requires\": [{\"fact\": \"water\", \"min\": 25, \"label\": \"Water proficiency\"}]}");
        FakeFacts facts = new FakeFacts();
        facts.numbers.put("water", 12.4);
        assertEquals(
                "Needs Water proficiency 25 (you have 12.4)", Requirements.firstUnmet(reqs, facts));
        facts.numbers.put("water", 25.0);
        assertEquals("", Requirements.firstUnmet(reqs, facts), "exactly the minimum is enough");
    }

    @Test
    void missingDataCountsAsZeroNotAsAnError() {
        var reqs =
                parse("{\"requires\": [{\"fact\": \"water\", \"min\": 25, \"label\": \"Water\"}]}");
        assertEquals("Needs Water 25 (you have 0)", Requirements.firstUnmet(reqs, new FakeFacts()));
    }

    @Test
    void knownRequiresEnoughOfTheListedValues() {
        var reqs =
                parse(
                        "{\"requires\": [{\"known\": \"spells\", \"count\": 2, \"of\": [\"a:x\", \"a:y\", \"a:z\"], \"label\": \"Elementary Water spells\"}]}");
        FakeFacts facts = new FakeFacts();
        assertEquals(
                "Needs 2 Elementary Water spells (you know 0)",
                Requirements.firstUnmet(reqs, facts));
        facts.lists.put("spells", Set.of("a:x", "other:thing"));
        assertEquals(
                "Needs 2 Elementary Water spells (you know 1)",
                Requirements.firstUnmet(reqs, facts),
                "values outside the list do not count");
        facts.lists.put("spells", Set.of("a:x", "a:z"));
        assertEquals("", Requirements.firstUnmet(reqs, facts));
    }

    @Test
    void knownNeverDemandsMoreThanExists() {
        var reqs =
                parse(
                        "{\"requires\": [{\"known\": \"spells\", \"count\": 2, \"of\": [\"a:only\"], \"label\": \"spells\"}]}");
        FakeFacts facts = new FakeFacts();
        assertFalse(Requirements.firstUnmet(reqs, facts).isEmpty());
        facts.lists.put("spells", Set.of("a:only"));
        assertEquals(
                "",
                Requirements.firstUnmet(reqs, facts),
                "a school with one spell per rank needs just that one");
    }

    @Test
    void knownWithNothingToKnowIsAlwaysMet() {
        assertEquals(
                "",
                Requirements.firstUnmet(
                        parse(
                                "{\"requires\": [{\"known\": \"spells\", \"count\": 2, \"of\": [], \"label\": \"x\"}]}"),
                        new FakeFacts()));
    }

    @Test
    void theFirstUnmetRequirementIsReported() {
        var reqs =
                parse(
                        "{\"requires\": [{\"fact\": \"water\", \"min\": 25, \"label\": \"Water\"}, {\"stat\": \"income\", \"min\": 100}]}");
        FakeFacts facts = new FakeFacts();
        facts.numbers.put("water", 30.0);
        assertEquals("Reach 100 income to unlock", Requirements.firstUnmet(reqs, facts));
        facts.numbers.put("water", 3.0);
        assertTrue(Requirements.firstUnmet(reqs, facts).startsWith("Needs Water 25"));
    }

    @Test
    void lacksBlocksWhatThePlayerAlreadyHas() {
        var reqs =
                parse(
                        "{\"requires\": [{\"lacks\": \"spells\", \"value\": \"a:x\", \"label\": \"Already learned\"}]}");
        FakeFacts facts = new FakeFacts();
        assertEquals("", Requirements.firstUnmet(reqs, facts));
        facts.lists.put("spells", Set.of("a:y"));
        assertEquals("", Requirements.firstUnmet(reqs, facts), "other values do not matter");
        facts.lists.put("spells", Set.of("a:x"));
        assertEquals("Already learned", Requirements.firstUnmet(reqs, facts));
    }

    @Test
    void isOwnedOnlyReactsToLacks() {
        var reqs =
                parse(
                        "{\"requires\": [{\"fact\": \"water\", \"min\": 99, \"label\": \"Water\"}, {\"lacks\": \"spells\", \"value\": \"a:x\"}]}");
        FakeFacts facts = new FakeFacts();
        assertFalse(
                Requirements.isOwned(reqs, facts),
                "a missing prerequisite is a lock, not ownership");
        facts.lists.put("spells", Set.of("a:x"));
        assertTrue(Requirements.isOwned(reqs, facts));
    }

    @Test
    void lacksHasADefaultReasonAndNeedsADeclaredFact() {
        var reqs = parse("{\"requires\": [{\"lacks\": \"spells\", \"value\": \"a:x\"}]}");
        FakeFacts facts = new FakeFacts();
        facts.lists.put("spells", Set.of("a:x"));
        assertEquals("Already owned", Requirements.firstUnmet(reqs, facts));
        assertThrows(
                IllegalArgumentException.class,
                () -> parse("{\"requires\": [{\"lacks\": \"ghost\", \"value\": \"a:x\"}]}"));
    }

    @Test
    void anUndeclaredFactIsRejectedAtLoadTimeAndNamesTheEntry() {
        var error =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> parse("{\"requires\": [{\"fact\": \"ghost\", \"min\": 1}]}"));
        assertTrue(
                error.getMessage().contains("test_entry") && error.getMessage().contains("ghost"));
    }

    @Test
    void aRequirementWithoutAKindIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> parse("{\"requires\": [{\"min\": 5}]}"));
    }

    @Test
    void numbersShowWholeValuesWithoutDecimals() {
        assertEquals("25", Numbers.plain(25.0));
        assertEquals("0.3", Numbers.plain(0.25));
        assertEquals("38.3", Numbers.plain(38.27));
    }
}
