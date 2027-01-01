package com.equivalentaccess.features.economy.data.parsers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.DataReadEntity;
import com.equivalentaccess.features.economy.domain.entities.ListReadEntity;
import com.equivalentaccess.features.economy.domain.entities.ReadEntryEntity;
import com.equivalentaccess.features.economy.domain.entities.TextReadEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** What a value rule reads out of a data component written as JSON. */
public final class ComponentDataParser {
    /** The step of a path that goes through every entry. */
    private static final String EVERY = "*";

    /** A step that names a position in a list, short enough to be a number. */
    private static final Pattern POSITION = Pattern.compile("[0-9]{1,9}");

    /** Holds functions only: never made. */
    private ComponentDataParser() {}

    /**
     * A text when the path leads to one value; otherwise the names and levels found there, whether
     * written as a map of name to level, a list of names or a list of objects.
     */
    public static Optional<DataReadEntity> read(JsonElement written, DataKeyEntity key) {
        List<JsonElement> found = List.of(written);
        boolean many = false;
        for (String step : key.field().map(path -> path.split("\\.")).orElse(new String[0])) {
            many |= step.equals(EVERY);
            found = found.stream().flatMap(element -> follow(element, step)).toList();
        }
        if (found.isEmpty()) return Optional.empty();
        if (!many && found.get(0).isJsonPrimitive()) {
            return Optional.of(new TextReadEntity(found.get(0).getAsString()));
        }
        List<ReadEntryEntity> entries = new ArrayList<>();
        found.forEach(element -> gather(element, key, entries));
        return entries.isEmpty() ? Optional.empty() : Optional.of(new ListReadEntity(entries));
    }

    /**
     * The data a new rule over this component could read: the whole of it, or else the first of its
     * fields that holds a text or names. Empty for data a rule cannot use, such as a number.
     */
    public static Optional<Map.Entry<DataKeyEntity, DataReadEntity>> find(
            String component, JsonElement written) {
        List<Optional<String>> fields = new ArrayList<>();
        fields.add(Optional.empty());
        if (written.isJsonObject()) {
            written.getAsJsonObject().keySet().forEach(field -> fields.add(Optional.of(field)));
        }
        for (Optional<String> field : fields) {
            JsonElement there =
                    field.map(name -> written.getAsJsonObject().get(name)).orElse(written);
            // a number or a switch read as text would name nothing
            if (there.isJsonPrimitive() && !there.getAsJsonPrimitive().isString()) continue;
            DataKeyEntity key = new DataKeyEntity(component, field, "id", "level");
            Optional<DataReadEntity> read = read(written, key);
            if (read.isPresent()) return Optional.of(Map.entry(key, read.get()));
        }
        return Optional.empty();
    }

    /** What one step of the path leads to from here. */
    private static Stream<JsonElement> follow(JsonElement element, String step) {
        if (step.equals(EVERY)) {
            if (element.isJsonArray()) return element.getAsJsonArray().asList().stream();
            if (element.isJsonObject()) {
                return element.getAsJsonObject().entrySet().stream().map(e -> e.getValue());
            }
            return Stream.empty();
        }
        if (element.isJsonArray()) return at(element.getAsJsonArray(), step);
        return element.isJsonObject()
                ? Stream.ofNullable(element.getAsJsonObject().get(step))
                : Stream.empty();
    }

    /** The entry at the position a step names, counted from 0; nothing for any other step. */
    private static Stream<JsonElement> at(JsonArray list, String step) {
        if (!POSITION.matcher(step).matches()) return Stream.empty();
        int position = Integer.parseInt(step);
        return position < list.size() ? Stream.of(list.get(position)) : Stream.empty();
    }

    /** Adds the entries the element holds, up to the most a stack is read for. */
    private static void gather(
            JsonElement element, DataKeyEntity key, List<ReadEntryEntity> entries) {
        if (entries.size() >= Constants.Value.MOST_ENTRIES) return;
        if (element.isJsonArray()) {
            element.getAsJsonArray().forEach(one -> gather(one, key, entries));
        } else if (element.isJsonPrimitive()) {
            JsonPrimitive one = element.getAsJsonPrimitive();
            if (one.isString()) add(entries, one.getAsString(), BigDecimal.ONE);
        } else if (element.isJsonObject()) {
            object(element.getAsJsonObject(), key, entries);
        }
    }

    /** An object that names itself is one entry; a map of name to number is one for each. */
    private static void object(
            JsonObject object, DataKeyEntity key, List<ReadEntryEntity> entries) {
        Optional<JsonPrimitive> name = primitive(object.get(key.name()));
        if (name.filter(JsonPrimitive::isString).isPresent()) {
            BigDecimal level =
                    primitive(object.get(key.level()))
                            .filter(JsonPrimitive::isNumber)
                            .map(JsonPrimitive::getAsBigDecimal)
                            .orElse(BigDecimal.ONE);
            add(entries, name.get().getAsString(), level);
            return;
        }
        // an object that names itself with something else than a text is not a map of levels
        boolean map =
                !object.has(key.name())
                        && object.entrySet().stream()
                                .allMatch(e ->
                                        primitive(e.getValue())
                                                .filter(JsonPrimitive::isNumber)
                                                .isPresent());
        if (map) {
            object.entrySet()
                    .forEach(e -> add(entries, e.getKey(), e.getValue().getAsBigDecimal()));
        }
    }

    /** The element as one value, if it is one. */
    private static Optional<JsonPrimitive> primitive(JsonElement element) {
        return Optional.ofNullable(element)
                .filter(JsonElement::isJsonPrimitive)
                .map(JsonElement::getAsJsonPrimitive);
    }

    /** Keeps the entry, its level held between 0 and the highest and cut to a few decimals. */
    private static void add(List<ReadEntryEntity> entries, String name, BigDecimal level) {
        if (entries.size() >= Constants.Value.MOST_ENTRIES) return;
        BigDecimal kept =
                level.max(BigDecimal.ZERO)
                        .min(BigDecimal.valueOf(Constants.Value.MOST_LEVEL))
                        .setScale(Constants.Value.LEVEL_DECIMALS, RoundingMode.HALF_UP)
                        .stripTrailingZeros();
        kept = kept.setScale(Math.max(0, kept.scale()));
        entries.add(
                new ReadEntryEntity(
                        name,
                        AmountEntity.of(
                                kept.unscaledValue().longValueExact(),
                                BigDecimal.ONE.movePointRight(kept.scale()).longValueExact())));
    }
}
