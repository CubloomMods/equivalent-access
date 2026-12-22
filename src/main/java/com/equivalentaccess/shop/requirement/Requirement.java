package com.equivalentaccess.shop.requirement;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/** A condition a shop entry may demand before it can be bought. `unmet` returns the reason shown to the player, empty when satisfied. */
public sealed interface Requirement permits Requirement.Stat, Requirement.Minimum, Requirement.Known, Requirement.Lacks {
    Optional<String> unmet(FactSource facts);

    /** An Equivalent Access statistic must reach a value (this is what the older `unlock` field means). */
    record Stat(String stat, long value) implements Requirement {
        @Override
        public Optional<String> unmet(FactSource facts) {
            if (facts.stat(stat).compareTo(BigInteger.valueOf(value)) >= 0) return Optional.empty();
            return Optional.of("Reach " + facts.describeStat(stat, value) + " to unlock");
        }
    }

    /** A numeric fact must be at least `min`, e.g. proficiency in a school of magic. */
    record Minimum(String fact, double min, String label) implements Requirement {
        @Override
        public Optional<String> unmet(FactSource facts) {
            OptionalDouble have = facts.number(fact);
            if (have.isPresent() && have.getAsDouble() >= min) return Optional.empty();
            return Optional.of("Needs " + label + " " + Numbers.plain(min) + " (you have " + Numbers.plain(have.orElse(0)) + ")");
        }
    }

    /** At least `count` of the listed values must be present in a list fact, e.g. two known spells of the previous rank. */
    record Known(String fact, int count, List<String> of, String label) implements Requirement {
        public int needed() {
            return Math.min(count, of.size());
        }

        public int have(FactSource facts) {
            var present = facts.values(fact);
            return (int) of.stream().filter(present::contains).count();
        }

        @Override
        public Optional<String> unmet(FactSource facts) {
            int have = have(facts);
            if (have >= needed()) return Optional.empty();
            return Optional.of("Needs " + needed() + " " + label + " (you know " + have + ")");
        }
    }

    /** `value` must NOT be in a list fact yet: keeps a player from paying for something they already have. */
    record Lacks(String fact, String value, String reason) implements Requirement {
        @Override
        public Optional<String> unmet(FactSource facts) {
            return facts.values(fact).contains(value) ? Optional.of(reason) : Optional.empty();
        }
    }
}
