package com.equivalentaccess.features.surveyor.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.entities.CommandFinderEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceFactsEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** One entry of {@code places} in {@code compasses/places.json}. */
public record PlaceModel(
        String id,
        List<String> structures,
        Optional<String> name,
        long price,
        Optional<String> category,
        String look,
        PlaceFactsEntity facts,
        Optional<CommandFinderEntity> finder,
        List<String> dimensions) {
    /** What an item or creature id looks like. */
    private static final Pattern ID = Pattern.compile(Constants.Compass.ID_PATTERN);

    /** Keeps its own copies of the lists. */
    public PlaceModel {
        structures = List.copyOf(structures);
        dimensions = List.copyOf(dimensions);
    }

    /**
     * Reads an entry. It names a {@code structure}, or {@code structures} or a {@code command} with
     * an {@code id} of their own; raises when it names none of them.
     */
    public static PlaceModel fromJson(JsonObject root) {
        List<String> structures = new ArrayList<>();
        text(root, "structure").ifPresent(structures::add);
        JsonArray list =
                root.has("structures") ? root.getAsJsonArray("structures") : new JsonArray();
        for (JsonElement each : list) structures.add(each.getAsString());
        Optional<CommandFinderEntity> finder = finder(root);
        if (structures.isEmpty() && finder.isEmpty()) {
            throw new IllegalArgumentException("a place names no structure and no command");
        }
        Optional<String> given = text(root, "id");
        if (given.isEmpty() && (finder.isPresent() || structures.size() > 1)) {
            throw new IllegalArgumentException(
                    "a place of a command or of several structures needs an id");
        }
        String id = given.orElseGet(() -> structures.get(0));
        long price = root.has("price") ? Math.max(0, root.get("price").getAsLong()) : 0;
        String look = text(root, "look").orElse(id.substring(id.indexOf(':') + 1));
        return new PlaceModel(
                id,
                structures,
                text(root, "name"),
                price,
                text(root, "category"),
                look,
                facts(root),
                finder,
                wellFormed(root, "dimensions").toList());
    }

    /** What the entry says of the place; anything it leaves out is simply not shown. */
    private static PlaceFactsEntity facts(JsonObject root) {
        Optional<Integer> danger =
                Optional.ofNullable(root.get("danger"))
                        .filter(value -> !value.isJsonNull())
                        .map(value ->
                                Math.max(
                                        0,
                                        Math.min(Constants.Compass.MOST_DANGER, value.getAsInt())));
        return new PlaceFactsEntity(
                danger,
                ids(root, "residents"),
                ids(root, "loot"),
                ids(root, "only"),
                text(root, "description"));
    }

    /** The well formed ids of a list, as many as a page shows. */
    private static List<String> ids(JsonObject root, String key) {
        return wellFormed(root, key).limit(Constants.Compass.MOST_SHOWN).toList();
    }

    /** Every well formed id of a list. */
    private static Stream<String> wellFormed(JsonObject root, String key) {
        JsonArray list = root.has(key) ? root.getAsJsonArray(key) : new JsonArray();
        return list.asList().stream()
                .filter(JsonElement::isJsonPrimitive)
                .map(JsonElement::getAsString)
                .filter(id -> ID.matcher(id).matches());
    }

    /** The command that finds the place, when the entry names one and where it answers. */
    private static Optional<CommandFinderEntity> finder(JsonObject root) {
        // the server runs it without the slash chat needs
        Optional<String> command =
                text(root, "command").map(value -> value.strip().replaceFirst("^/", ""));
        if (command.isEmpty()) return Optional.empty();
        String storage =
                text(root, "result")
                        .filter(id -> ID.matcher(id).matches())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "a command needs the storage it answers in as result"));
        return Optional.of(new CommandFinderEntity(command.get(), storage));
    }

    /** A text of the entry that is there and not blank. */
    private static Optional<String> text(JsonObject root, String key) {
        return Optional.ofNullable(root.get(key))
                .filter(value -> !value.isJsonNull())
                .map(JsonElement::getAsString)
                .filter(value -> !value.isBlank());
    }

    /** The place the entry defines. */
    public PlaceEntity toEntity() {
        return new PlaceEntity(
                id, structures, name, price, category, look, facts, finder, dimensions);
    }
}
