package com.equivalentaccess.features.economy.data.parsers;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.ScaleRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.TableRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Reads the rules of a values entry: one written on the entry as {@code by}, or a {@code rules}
 * list. Anything wrong throws, saying what.
 */
public final class ValueRuleParser {
    /** The words of one rule. */
    private static final Set<String> WORDS = Set.of("by", "field", "prices", "times");

    /** Holds functions only: never made. */
    private ValueRuleParser() {}

    /** The entry's rules in order; none when it has no word of a rule. */
    public static List<ValueRuleEntity> parse(JsonObject entry) {
        boolean inline = entry.keySet().stream().anyMatch(WORDS::contains);
        if (!entry.has("rules")) return inline ? List.of(rule(entry)) : List.of();
        if (inline) throw new IllegalArgumentException("use either rules or by, not both");
        List<ValueRuleEntity> rules = new ArrayList<>();
        for (JsonElement element : entry.getAsJsonArray("rules")) {
            JsonObject written = element.getAsJsonObject();
            if (!WORDS.containsAll(written.keySet())) {
                throw new IllegalArgumentException("a rule only has by, field, prices and times");
            }
            rules.add(rule(written));
        }
        if (rules.isEmpty()) throw new IllegalArgumentException("rules is empty");
        return rules;
    }

    /** One rule; other words of the object are not looked at. */
    private static ValueRuleEntity rule(JsonObject written) {
        if (!written.has("by") || written.has("prices") == written.has("times")) {
            throw new IllegalArgumentException("a rule needs by, and prices or times");
        }
        DataKeyEntity key =
                new DataKeyEntity(
                        name(written.get("by")),
                        Optional.ofNullable(written.get("field")).map(ValueRuleParser::name));
        boolean table = written.has("prices");
        Map<String, AmountEntity> read =
                table
                        ? prices(written.getAsJsonObject("prices"))
                        : factors(written.getAsJsonObject("times"));
        if (read.isEmpty()) throw new IllegalArgumentException("nothing is listed");
        return table ? new TableRuleEntity(key, read) : new ScaleRuleEntity(key, read);
    }

    /** A text that is not empty. */
    private static String name(JsonElement element) {
        JsonPrimitive written = element.getAsJsonPrimitive();
        if (!written.isString() || written.getAsString().isEmpty()) {
            throw new IllegalArgumentException("a name is a text");
        }
        return written.getAsString();
    }

    /** Both ways of writing a table: a name with its price, or a price with its names. */
    private static Map<String, AmountEntity> prices(JsonObject table) {
        Map<String, AmountEntity> result = new LinkedHashMap<>();
        table.entrySet()
                .forEach(line -> {
                    if (!line.getValue().isJsonArray()) {
                        add(
                                result,
                                line.getKey(),
                                line.getValue().getAsBigDecimal().longValueExact());
                        return;
                    }
                    long price = Long.parseLong(line.getKey());
                    line.getValue().getAsJsonArray().forEach(one -> add(result, name(one), price));
                });
        return result;
    }

    /** Keeps one name's price, which is whole, 0 or more and given once. */
    private static void add(Map<String, AmountEntity> table, String name, long price) {
        if (table.put(name, AmountEntity.of(price)) != null) {
            throw new IllegalArgumentException(name + " is listed twice");
        }
    }

    /** A factor of 0 or more for each level, decimals included. */
    private static Map<String, AmountEntity> factors(JsonObject table) {
        Map<String, AmountEntity> result = new LinkedHashMap<>();
        table.entrySet().forEach(line -> result.put(line.getKey(), exact(line.getValue())));
        return result;
    }

    /** A written number as an exact amount; below 0 or too long to hold throws. */
    private static AmountEntity exact(JsonElement element) {
        BigDecimal written = element.getAsBigDecimal();
        BigDecimal number = written.setScale(Math.max(0, written.scale()));
        return AmountEntity.of(
                number.unscaledValue().longValueExact(),
                BigDecimal.ONE.movePointRight(number.scale()).longValueExact());
    }
}
