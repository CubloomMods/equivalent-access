package com.equivalentaccess.features.economy.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.TableLineEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.List;
import java.util.Optional;

/**
 * One values file as it is written, so that a change keeps what it does not touch.
 *
 * @param root the whole file, which has a {@code values} object
 */
public record ValuesFileModel(JsonObject root) {
    /** Whether the file has this entry. */
    public boolean has(String key) {
        return values().has(key);
    }

    /**
     * Writes a value. The entry stays or becomes an object when it is one, or when {@code
     * saysMore}: a lesson or rules from any file would be dropped by a plain number.
     */
    public void setValue(String key, long amount, boolean saysMore) {
        JsonElement written = values().get(key);
        if (!saysMore && (written == null || !written.isJsonObject())) {
            values().addProperty(key, amount);
            return;
        }
        JsonObject entry = objectOf(key, Optional.empty());
        entry.addProperty("value", amount);
        values().add(key, entry);
    }

    /**
     * Writes what a sale teaches, empty for nothing, keeping the value of the entry or else {@code
     * elsewhere}, the value another file gives it.
     */
    public void setLearns(String key, Optional<String> target, Optional<Long> elsewhere) {
        JsonObject entry = objectOf(key, elsewhere);
        target.ifPresentOrElse(
                item -> entry.addProperty("learns", item),
                () -> entry.addProperty("learns", false));
        values().add(key, entry);
    }

    /**
     * Writes one line of a table. {@code merged} is the entry as all files and datapacks write it,
     * {@code elsewhere} its value in them. False, changing nothing, when the entry writes a rule
     * for other data beside its value.
     */
    public boolean setLine(
            TableLineEntity line, Optional<JsonElement> merged, Optional<Long> elsewhere) {
        JsonObject all =
                merged.filter(JsonElement::isJsonObject)
                        .map(JsonElement::getAsJsonObject)
                        .orElseGet(JsonObject::new);
        if (!all.has("rules") && reads(all).isPresent() && !takes(all, line)) {
            return false;
        }
        JsonObject entry = objectOf(line.entry(), elsewhere);
        if (all.has("rules")) {
            // a list is replaced as a whole, so the file gets all of it
            JsonArray rules = all.getAsJsonArray("rules").deepCopy();
            JsonObject rule = ruleFor(rules, line);
            write(rule.getAsJsonObject("prices"), rule.getAsJsonObject("prices"), line, false);
            entry.add("rules", rules);
        } else {
            words(entry, line);
            if (!entry.has("prices")) entry.add("prices", new JsonObject());
            JsonObject known = all.has("prices") ? all.getAsJsonObject("prices") : new JsonObject();
            write(entry.getAsJsonObject("prices"), known, line, true);
        }
        values().add(line.entry(), entry);
        return true;
    }

    /** The rule of the list that reads the line's data, added at its end when none does. */
    private static JsonObject ruleFor(JsonArray rules, TableLineEntity line) {
        for (JsonElement element : rules) {
            JsonObject rule = element.getAsJsonObject();
            if (takes(rule, line)) return rule;
        }
        JsonObject rule = new JsonObject();
        words(rule, line);
        rule.add("prices", new JsonObject());
        rules.add(rule);
        return rule;
    }

    /** Whether the rule is the table over the line's data: of its kind and reading the same. */
    private static boolean takes(JsonObject rule, TableLineEntity line) {
        DataKeyEntity key = line.key();
        return rule.has(line.list() ? "each" : "by")
                && !rule.has("times")
                && reads(rule).filter(full(line)::equals).isPresent()
                && word(rule, "field").equals(key.field())
                && word(rule, "name").orElse("id").equals(key.name())
                && word(rule, "level").orElse("level").equals(key.level());
    }

    /** The text the rule writes under the word, if it does. */
    private static Optional<String> word(JsonObject rule, String word) {
        return Optional.ofNullable(rule.get(word)).map(JsonElement::getAsString);
    }

    /** Writes what a rule reads. */
    private static void words(JsonObject rule, TableLineEntity line) {
        DataKeyEntity key = line.key();
        rule.addProperty(line.list() ? "each" : "by", key.component());
        key.field().ifPresent(field -> rule.addProperty("field", field));
        if (!key.name().equals("id")) rule.addProperty("name", key.name());
        if (!key.level().equals("level")) rule.addProperty("level", key.level());
    }

    /**
     * Puts the line into {@code table}. {@code known} is the whole table as merged: a name it lists
     * under a price is taken from there, so that it has one price. {@code merges} says that the
     * table is laid over others, where a line is only taken out by saying so.
     */
    private static void write(
            JsonObject table, JsonObject known, TableLineEntity line, boolean merges) {
        for (String price : List.copyOf(known.keySet())) {
            JsonElement listed = known.get(price);
            if (!listed.isJsonArray()) continue;
            JsonArray names = listed.getAsJsonArray().deepCopy();
            if (!names.remove(new JsonPrimitive(line.name()))) continue;
            if (!names.isEmpty()) {
                table.add(price, names);
            } else if (merges) {
                JsonObject gone = new JsonObject();
                gone.addProperty("remove", true);
                table.add(price, gone);
            } else {
                table.remove(price);
            }
        }
        JsonElement levels = known.get(line.name());
        if (levels != null && levels.isJsonArray()) {
            JsonArray changed = levels.getAsJsonArray().deepCopy();
            changed.set(0, new JsonPrimitive(line.value()));
            table.add(line.name(), changed);
        } else {
            table.addProperty(line.name(), line.value());
        }
    }

    /** The data a rule reads, with its mod; empty for no rule. */
    private static Optional<String> reads(JsonObject rule) {
        JsonElement written = rule.has("by") ? rule.get("by") : rule.get("each");
        return Optional.ofNullable(written).map(element -> full(element.getAsString()));
    }

    /** The data of the line's rule, with its mod. */
    private static String full(TableLineEntity line) {
        return full(line.key().component());
    }

    /** The id with its mod; the game's own when it has none. */
    private static String full(String id) {
        return id.indexOf(':') < 0 ? "minecraft:" + id : id;
    }

    /** Takes the whole entry out. */
    public void remove(String key) {
        values().remove(key);
    }

    /** The entries. */
    private JsonObject values() {
        return root.getAsJsonObject(Constants.Value.VALUES_SECTION);
    }

    /** The entry as an object, starting from the value it has here or {@code elsewhere}. */
    private JsonObject objectOf(String key, Optional<Long> elsewhere) {
        JsonElement written = values().get(key);
        if (written != null && written.isJsonObject()) return written.getAsJsonObject();
        JsonObject entry = new JsonObject();
        if (written != null) {
            entry.add("value", written);
        } else {
            elsewhere.ifPresent(amount -> entry.addProperty("value", amount));
        }
        return entry;
    }
}
