package com.equivalentaccess.features.shop.domain;

import com.equivalentaccess.features.condition.domain.Requirement;
import com.equivalentaccess.features.condition.domain.Requirements;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One shop = one tab in the Codex, defined by config/equivalent_access/shops/<name>.json: { "id":
 * "library", "title": "Library", "icon": "mod:item", "order": 20, "categories": [ {"id": "fire",
 * "name": "Fire", "icon": "mod:item"} ], "entries": [ {"id": "x", "category": "fire", "name": "Fire
 * Ball", "note": "Elementary", "price": 15000, "stack": {"id": "mod:item", "count": 1,
 * "components": {...}}, "unlock": {"stat": "income", "value": 100}, "limit": 1} ] } An entry may
 * list "details": extra lines shown in its tooltip (e.g. "Mana cost: 10"), so the row itself can
 * stay short. An entry with "commands": ["mushoku spell give mod:x"] runs them as the player
 * (%player% = their name, permission level 4) instead of giving the stack; the stack is then only
 * its icon. The purchase is charged only if every command succeeds. A "price" is a number, or
 * {"perMissing": 60, "fact": "id", "target": 40} (see Price). An entry with commands may list
 * "verify": conditions checked with a fresh read of the player's data after the commands ran; if
 * they do not hold the purchase is refunded. Optional "facts" ({"id": "<nbt path in the player's
 * saved data>"}) and per-entry "requires" are described in condition/Requirements.
 */
public record Shop(
        String id,
        String title,
        String icon,
        int order,
        Map<String, String> facts,
        List<Category> categories,
        List<Entry> entries) {
    public record Category(String id, String name, String icon) {}

    public record Entry(
            String id,
            String category,
            String name,
            String note,
            Price price,
            JsonObject stack,
            List<Requirement> requires,
            int limit,
            List<String> commands,
            List<String> details,
            List<Requirement> verify) {
        /**
         * Entries with commands teach or trigger something instead of handing over their stack
         * (which is then only the icon).
         */
        public boolean runsCommands() {
            return !commands.isEmpty();
        }
    }

    public static Shop parse(JsonObject o) {
        List<Category> cats = new ArrayList<>();
        for (JsonElement e : arr(o, "categories")) {
            JsonObject c = e.getAsJsonObject();
            cats.add(
                    new Category(
                            c.get("id").getAsString(),
                            c.get("name").getAsString(),
                            str(c, "icon", "minecraft:book")));
        }
        Map<String, String> facts = new LinkedHashMap<>();
        if (o.has("facts"))
            o.getAsJsonObject("facts")
                    .entrySet()
                    .forEach(f -> facts.put(f.getKey(), f.getValue().getAsString()));
        List<Entry> entries = new ArrayList<>();
        for (JsonElement e : arr(o, "entries")) {
            JsonObject x = e.getAsJsonObject();
            String id = x.get("id").getAsString();
            List<String> commands = strings(x, "commands");
            List<Requirement> verify = Requirements.parseList(id, arr(x, "verify"), facts);
            if (!verify.isEmpty() && commands.isEmpty()) {
                throw new IllegalArgumentException(
                        "entry '"
                                + id
                                + "': \"verify\" checks what commands did, but the entry has no commands");
            }
            entries.add(
                    new Entry(
                            id,
                            str(x, "category", ""),
                            str(x, "name", ""),
                            str(x, "note", ""),
                            Price.parse(id, x.get("price"), facts),
                            x.getAsJsonObject("stack"),
                            Requirements.parse(id, x, facts),
                            x.has("limit") ? x.get("limit").getAsInt() : 0,
                            commands,
                            strings(x, "details"),
                            verify));
        }
        return new Shop(
                o.get("id").getAsString(),
                str(o, "title", o.get("id").getAsString()),
                str(o, "icon", "minecraft:book"),
                o.has("order") ? o.get("order").getAsInt() : 30,
                Map.copyOf(facts),
                cats,
                entries);
    }

    private static List<String> strings(JsonObject o, String key) {
        List<String> out = new ArrayList<>();
        for (JsonElement e : arr(o, key)) out.add(e.getAsString());
        return List.copyOf(out);
    }

    private static JsonArray arr(JsonObject o, String key) {
        return o.has(key) ? o.getAsJsonArray(key) : new JsonArray();
    }

    private static String str(JsonObject o, String key, String fallback) {
        return o.has(key) ? o.get(key).getAsString() : fallback;
    }
}
