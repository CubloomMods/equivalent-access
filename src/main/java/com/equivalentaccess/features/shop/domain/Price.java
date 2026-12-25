package com.equivalentaccess.features.shop.domain;

import com.equivalentaccess.features.condition.domain.FactSource;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Map;

/**
 * What an entry costs one player. Either a fixed amount, or an amount per unit still missing from a
 * numeric fact up to a target (for example "60 EMC for every point of Knowledge between what you
 * have and 40"). The server works the price out from the player's own data every time it shows or
 * sells the entry.
 */
public sealed interface Price permits Price.Fixed, Price.PerMissing {
    long of(FactSource facts);

    record Fixed(long emc) implements Price {
        @Override
        public long of(FactSource facts) {
            return emc;
        }
    }

    /**
     * `perMissing` EMC for each unit between the fact's value (missing data counts as 0) and
     * `target`, rounded up; nothing missing costs 0.
     */
    record PerMissing(String fact, double target, double perMissing) implements Price {
        private static final double NOISE =
                1e-9; // a missing amount of 12.000000000000002 must not cost a whole extra EMC

        @Override
        public long of(FactSource facts) {
            double missing = target - facts.number(fact).orElse(0);
            if (missing <= 0) return 0;
            return Math.max(1, (long) Math.ceil(missing * perMissing - NOISE));
        }
    }

    /**
     * A number is a fixed price; an object {"perMissing": 60, "fact": "water", "target": 40} scales
     * with a declared fact.
     */
    static Price parse(String entryId, JsonElement element, Map<String, String> facts) {
        if (!element.isJsonObject()) return new Fixed(element.getAsLong());
        JsonObject o = element.getAsJsonObject();
        String fact = o.get("fact").getAsString();
        if (!facts.containsKey(fact)) {
            throw new IllegalArgumentException(
                    "entry '" + entryId + "': the price uses the undeclared fact '" + fact + "'");
        }
        double per = o.get("perMissing").getAsDouble();
        if (per <= 0)
            throw new IllegalArgumentException(
                    "entry '" + entryId + "': perMissing must be above 0");
        return new PerMissing(fact, o.get("target").getAsDouble(), per);
    }
}
