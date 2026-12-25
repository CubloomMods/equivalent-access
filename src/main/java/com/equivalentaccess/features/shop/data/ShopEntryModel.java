package com.equivalentaccess.features.shop.data;

import com.equivalentaccess.features.condition.data.RequirementModel;
import com.equivalentaccess.features.shop.domain.ShopEntry;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** One element of {@code entries}. */
record ShopEntryModel(
        String id,
        String category,
        String name,
        String note,
        PriceModel price,
        String stackJson,
        List<RequirementModel> requires,
        int limit,
        List<String> commands,
        List<String> details,
        List<RequirementModel> verify) {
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
    ShopEntry toEntity() {
        return new ShopEntry(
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

    private static String text(JsonObject o, String key) {
        return o.has(key) ? o.get(key).getAsString() : "";
    }

    private static List<String> strings(JsonObject o, String key) {
        List<String> out = new ArrayList<>();
        for (JsonElement element : array(o, key)) out.add(element.getAsString());
        return List.copyOf(out);
    }

    private static JsonArray array(JsonObject o, String key) {
        return o.has(key) ? o.getAsJsonArray(key) : new JsonArray();
    }
}
