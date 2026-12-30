package com.equivalentaccess.features.economy.data.repositories;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.data.datasources.ValuesFileDataSource;
import com.equivalentaccess.features.economy.data.models.ValuesModel;
import com.equivalentaccess.features.economy.domain.entities.ValueEntryEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.features.economy.domain.repositories.OverrideRepository;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

/** The changes of {@code values.json}. */
public final class JsonOverrideRepository implements OverrideRepository {
    /** The values file, read again when it changes. */
    private final ReloadingConfigCache<ValuesModel, ValueOverridesEntity> config;

    /** Writes the changes commands make. */
    private final ValuesFileDataSource file;

    /**
     * Reads {@code source}, looking at it no more often than {@code clock} allows, and writes
     * changes to {@code file}.
     */
    public JsonOverrideRepository(
            ConfigDataSource<ValuesModel> source, ValuesFileDataSource file, LongSupplier clock) {
        this.config =
                new ReloadingConfigCache<>(
                        source, ValuesModel::toOverrides, ValueOverridesEntity.NONE, clock);
        this.file = file;
    }

    /** The pack's current changes. */
    @Override
    public ValueOverridesEntity get() {
        return config.get();
    }

    /** Whether the values file has the entry; one that cannot be read has none. */
    @Override
    public boolean inFile(String key) {
        try {
            // a file may only turn the built-in values off, and then has no list
            JsonObject root = file.read();
            return root.has("values") && root.getAsJsonObject("values").has(key);
        } catch (ConfigException ex) {
            return false;
        }
    }

    /** Writes a value beside what the entry teaches, or takes the whole entry out when empty. */
    @Override
    public Optional<Failure> change(String itemId, Optional<Long> value) {
        return rewrite(
                itemId,
                values ->
                        value.ifPresentOrElse(
                                amount -> setValue(values, itemId, amount),
                                () -> values.remove(itemId)));
    }

    /** Writes what a sale teaches, keeping the entry's value. */
    @Override
    public Optional<Failure> teach(String itemId, Optional<String> target) {
        return rewrite(
                itemId,
                values -> {
                    JsonObject entry = objectOf(values, itemId);
                    target.ifPresentOrElse(
                            item -> entry.addProperty("learns", item),
                            () -> entry.addProperty("learns", false));
                    values.add(itemId, entry);
                });
    }

    /** A number, unless a datapack's lesson or rules would be dropped by one. */
    private void setValue(JsonObject values, String itemId, long amount) {
        JsonElement written = values.get(itemId);
        boolean object = written != null && written.isJsonObject();
        ValueEntryEntity known = known(itemId);
        if (!object && known.learns().isEmpty() && known.rules().isEmpty()) {
            values.addProperty(itemId, amount);
            return;
        }
        JsonObject entry = objectOf(values, itemId);
        entry.addProperty("value", amount);
        values.add(itemId, entry);
    }

    /** The item's entry as an object, starting from the value it has here or in a datapack. */
    private JsonObject objectOf(JsonObject values, String itemId) {
        JsonElement written = values.get(itemId);
        if (written != null && written.isJsonObject()) return written.getAsJsonObject();
        JsonObject entry = new JsonObject();
        if (written != null) {
            entry.add("value", written);
        } else {
            known(itemId).value().ifPresent(amount -> entry.addProperty("value", amount));
        }
        return entry;
    }

    /** What every layer together says of the item. */
    private ValueEntryEntity known(String itemId) {
        return get().items().getOrDefault(itemId, ValueEntryEntity.EMPTY);
    }

    /** Reads the file, changes its values and writes it back; a broken file is left alone. */
    private Optional<Failure> rewrite(String itemId, Consumer<JsonObject> edit) {
        try {
            JsonObject root = file.read();
            if (!root.has("values")) root.add("values", new JsonObject());
            edit.accept(root.getAsJsonObject("values"));
            file.write(root);
            return Optional.empty();
        } catch (ConfigException ex) {
            Constants.Mod.LOG.error("Could not change the entry of {}", itemId, ex);
            return Failure.of(Enums.FailureReason.BROKEN);
        }
    }
}
