package com.equivalentaccess.features.economy.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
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
