package com.equivalentaccess.features.economy.data.repositories;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.data.datasources.ValuesFileDataSource;
import com.equivalentaccess.features.economy.data.models.ValuesModel;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.features.economy.domain.repositories.OverrideEditorRepository;
import com.equivalentaccess.features.economy.domain.repositories.OverrideRepository;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.JsonObject;
import java.util.Optional;
import java.util.function.LongSupplier;

/** The changes of {@code values.json}. */
public final class JsonOverrideRepository implements OverrideRepository, OverrideEditorRepository {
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

    /** Writes one change to the values file. */
    @Override
    public Optional<Failure> change(String itemId, Optional<Long> value) {
        try {
            JsonObject root = file.read();
            if (!root.has("values")) root.add("values", new JsonObject());
            JsonObject values = root.getAsJsonObject("values");
            value.ifPresentOrElse(
                    amount -> values.addProperty(itemId, amount), () -> values.remove(itemId));
            file.write(root);
            return Optional.empty();
        } catch (ConfigException ex) {
            Constants.Mod.LOG.error("Could not change the value of {}", itemId, ex);
            return Failure.of(Enums.FailureReason.BROKEN);
        }
    }
}
