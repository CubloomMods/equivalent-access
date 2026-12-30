package com.equivalentaccess.features.economy.data.parsers;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.ListPriceEntity;
import com.equivalentaccess.features.economy.domain.entities.ListRuleEntity;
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
    private static final Set<String> WORDS =
            Set.of("by", "each", "field", "prices", "times", "per_level", "name", "level");

    /** The data that holds other items: their worth is already added to the holder's. */
    private static final Set<String> CONTENTS =
            Set.of("container", "bundle_contents", "charged_projectiles");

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
                throw new IllegalArgumentException(
                        "a rule has a word it does not know: " + written.keySet());
            }
            rules.add(rule(written));
        }
        if (rules.isEmpty()) throw new IllegalArgumentException("rules is empty");
        return rules;
    }

    /** One rule; other words of the object are not looked at. */
    private static ValueRuleEntity rule(JsonObject written) {
        if (written.has("by") == written.has("each")) {
            throw new IllegalArgumentException("a rule needs by or each, and only one");
        }
        boolean list = written.has("each");
        DataKeyEntity key =
                new DataKeyEntity(
                        component(written.get(list ? "each" : "by")),
                        Optional.ofNullable(written.get("field")).map(ValueRuleParser::name),
                        word(written, "name", "id"),
                        word(written, "level", "level"));
        return list ? list(written, key) : single(written, key);
    }

    /** A table or a multiplier over one value. */
    private static ValueRuleEntity single(JsonObject written, DataKeyEntity key) {
        if (written.has("prices") == written.has("times")) {
            throw new IllegalArgumentException("a rule needs by, and prices or times");
        }
        if (written.has("per_level") || written.has("name") || written.has("level")) {
            throw new IllegalArgumentException("per_level, name and level go with each");
        }
        boolean table = written.has("prices");
        Map<String, AmountEntity> read =
                table
                        ? prices(written.getAsJsonObject("prices"))
                        : factors(written.getAsJsonObject("times"));
        if (read.isEmpty()) throw new IllegalArgumentException("nothing is listed");
        return table ? new TableRuleEntity(key, read) : new ScaleRuleEntity(key, read);
    }

    /** A price for each name of a list. */
    private static ValueRuleEntity list(JsonObject written, DataKeyEntity key) {
        if (!written.has("prices") || written.has("times")) {
            throw new IllegalArgumentException("each takes prices");
        }
        Map<String, ListPriceEntity> prices = new LinkedHashMap<>();
        written.getAsJsonObject("prices")
                .entrySet()
                .forEach(line -> {
                    JsonElement value = line.getValue();
                    if (!value.isJsonArray()) {
                        add(prices, line.getKey(), new ListPriceEntity(whole(value), List.of()));
                        return;
                    }
                    List<JsonElement> listed = value.getAsJsonArray().asList();
                    if (listed.isEmpty()) {
                        throw new IllegalArgumentException(line.getKey() + " lists nothing");
                    }
                    // numbers are a price for each level; texts are names that share a price
                    if (listed.get(0).getAsJsonPrimitive().isNumber()) {
                        List<AmountEntity> levels =
                                listed.stream().map(ValueRuleParser::whole).toList();
                        add(prices, line.getKey(), new ListPriceEntity(levels.get(0), levels));
                        return;
                    }
                    AmountEntity price = AmountEntity.of(Long.parseLong(line.getKey()));
                    listed.forEach(
                            one -> add(prices, name(one), new ListPriceEntity(price, List.of())));
                });
        if (prices.isEmpty()) throw new IllegalArgumentException("nothing is listed");
        Optional<AmountEntity> perLevel =
                Optional.ofNullable(written.get("per_level")).map(ValueRuleParser::exact);
        if (perLevel.filter(AmountEntity::isZero).isPresent()) {
            throw new IllegalArgumentException("per_level is above 0");
        }
        return new ListRuleEntity(key, prices, perLevel);
    }

    /** The component a rule reads, which cannot be one of the contents. */
    private static String component(JsonElement element) {
        String written = name(element);
        // the game takes a name without a mod as one of its own
        String path = written.replaceFirst("^(minecraft)?:", "");
        if (CONTENTS.contains(path)) {
            throw new IllegalArgumentException(
                    written + " holds items, which are already paid for one by one");
        }
        return written;
    }

    /** The text under the word, or the default. */
    private static String word(JsonObject written, String word, String absent) {
        return written.has(word) ? name(written.get(word)) : absent;
    }

    /** A whole price of 0 or more. */
    private static AmountEntity whole(JsonElement element) {
        return AmountEntity.of(element.getAsBigDecimal().longValueExact());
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

    /** Keeps one name's price, which is whole and 0 or more. */
    private static void add(Map<String, AmountEntity> table, String name, long price) {
        add(table, name, AmountEntity.of(price));
    }

    /** Keeps what a name is listed with, which is given once. */
    private static <T> void add(Map<String, T> table, String name, T price) {
        if (table.put(name, price) != null) {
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
