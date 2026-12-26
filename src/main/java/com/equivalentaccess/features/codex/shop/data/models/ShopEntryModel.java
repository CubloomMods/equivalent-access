package com.equivalentaccess.features.codex.shop.data.models;

import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntryEntity;
import com.equivalentaccess.features.economy.condition.data.models.RequirementModel;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** One element of {@code entries}. */
record ShopEntryModel(
        String id,
        Optional<String> category,
        Optional<String> name,
        Optional<String> note,
        PriceModel price,
        String stackJson,
        List<RequirementModel> requires,
        int limit,
        List<String> commands,
        List<String> details,
        List<RequirementModel> verify) {
    /** Keeps its own copies of what it is given. */
    public ShopEntryModel {
        requires = List.copyOf(requires);
        commands = List.copyOf(commands);
        details = List.copyOf(details);
        verify = List.copyOf(verify);
    }

    /** Reads one element of the file; a missing required field throws. */
    static ShopEntryModel fromJson(JsonObject o, Map<String, String> facts) {
        String id = o.get("id").getAsString();
        List<String> commands = strings(o, "commands");
        List<RequirementModel> verify = RequirementModel.fromList(id, array(o, "verify"), facts);
        if (!verify.isEmpty() && commands.isEmpty()) {
            throw new IllegalArgumentException(
                    "entry '"
                            + id
                            + "': \"verify\" checks what commands did,"
                            + " but the entry has no commands");
        }
        return new ShopEntryModel(
                id,
                text(o, "category"),
                text(o, "name"),
                text(o, "note"),
                PriceModel.fromJson(id, o.get("price"), facts),
                o.getAsJsonObject("stack").toString(),
                RequirementModel.fromEntry(id, o, facts),
                o.has("limit") ? o.get("limit").getAsInt() : 0,
                commands,
                strings(o, "details"),
                verify);
    }

    /** The domain value of what was read. */
    ShopEntryEntity toEntity() {
        return new ShopEntryEntity(
                id,
                category,
                name,
                note,
                price.toEntity(),
                stackJson,
                requires.stream().map(RequirementModel::toEntity).toList(),
                limit,
                commands,
                details,
                verify.stream().map(RequirementModel::toEntity).toList());
    }

    /** A text setting that is present and not empty. */
    private static Optional<String> text(JsonObject o, String key) {
        return o.has(key)
                ? Optional.of(o.get(key).getAsString()).filter(t -> !t.isEmpty())
                : Optional.empty();
    }

    /** A list of texts; empty when absent. */
    private static List<String> strings(JsonObject o, String key) {
        List<String> out = new ArrayList<>();
        for (JsonElement element : array(o, key)) out.add(element.getAsString());
        return List.copyOf(out);
    }

    /** A list setting, or an empty one. */
    private static JsonArray array(JsonObject o, String key) {
        return o.has(key) ? o.getAsJsonArray(key) : new JsonArray();
    }
}
