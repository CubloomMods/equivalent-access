package com.equivalentaccess.features.condition.domain;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * A condition a shop entry may demand before it can be bought. `unmet` says why it is not
 * satisfied, empty when it is. Every reason comes in two sizes: a full sentence for tooltips and a
 * brief form for the narrow line under an entry's name.
 */
public sealed interface Requirement
        permits Requirement.Stat,
                Requirement.Minimum,
                Requirement.Below,
                Requirement.Known,
                Requirement.Lacks {
    Optional<Unmet> unmet(FactSource facts);

    record Unmet(String full, String brief) {}

    /**
     * An Equivalent Access statistic must reach a value (this is what the older `unlock` field
     * means).
     */
    record Stat(String stat, long value) implements Requirement {
        @Override
        public Optional<Unmet> unmet(FactSource facts) {
            if (facts.stat(stat).compareTo(BigInteger.valueOf(value)) >= 0) return Optional.empty();
            String sentence =
                    KilledStat.entity(stat).isPresent()
                            ? "Unlocked by " + facts.describeStat(stat, value)
                            : "Reach " + facts.describeStat(stat, value) + " to unlock";
            return Optional.of(new Unmet(sentence, facts.describeStatBrief(stat, value)));
        }
    }

    /**
     * A numeric fact must be at least `min`, e.g. proficiency in a school of magic. `brief` names
     * it in a few letters ("Water").
     */
    record Minimum(String fact, double min, String label, String brief) implements Requirement {
        @Override
        public Optional<Unmet> unmet(FactSource facts) {
            OptionalDouble have = facts.number(fact);
            if (have.isPresent() && have.getAsDouble() >= min) return Optional.empty();
            return Optional.of(
                    new Unmet(
                            "Needs "
                                    + label
                                    + " "
                                    + Numbers.plain(min)
                                    + " (you have "
                                    + Numbers.plain(have.orElse(0))
                                    + ")",
                            brief + " " + Numbers.plain(min)));
        }
    }

    /**
     * A numeric fact must stay below `max` (missing data counts as 0), e.g. a step that is only
     * open until a value is reached. `label` is the reason shown when it is not, and `brief` its
     * short form.
     */
    record Below(String fact, double max, String label, String brief) implements Requirement {
        @Override
        public Optional<Unmet> unmet(FactSource facts) {
            if (facts.number(fact).orElse(0) < max) return Optional.empty();
            return Optional.of(new Unmet(label, brief));
        }
    }

    /**
     * At least `count` of the listed values must be present in a list fact, e.g. two known spells
     * of the previous rank.
     */
    record Known(String fact, int count, List<String> of, String label, String brief)
            implements Requirement {
        public int needed() {
            return Math.min(count, of.size());
        }

        public int have(FactSource facts) {
            var present = facts.values(fact);
            return (int) of.stream().filter(present::contains).count();
        }

        @Override
        public Optional<Unmet> unmet(FactSource facts) {
            int have = have(facts);
            if (have >= needed()) return Optional.empty();
            return Optional.of(
                    new Unmet(
                            "Needs " + needed() + " " + label + " (you know " + have + ")", brief));
        }
    }

    /**
     * `value` must NOT be in a list fact yet: keeps a player from paying for something they already
     * have.
     */
    record Lacks(String fact, String value, String reason) implements Requirement {
        @Override
        public Optional<Unmet> unmet(FactSource facts) {
            return facts.values(fact).contains(value)
                    ? Optional.of(new Unmet(reason, reason))
                    : Optional.empty();
        }
    }
}
