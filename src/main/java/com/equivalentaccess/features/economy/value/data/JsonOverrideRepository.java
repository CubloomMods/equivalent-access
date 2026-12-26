package com.equivalentaccess.features.economy.value.data;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.value.domain.OverrideEditor;
import com.equivalentaccess.features.economy.value.domain.OverrideRepository;
import com.equivalentaccess.features.economy.value.domain.ValueOverrides;
import com.equivalentaccess.shared.config.ConfigException;
import com.equivalentaccess.shared.config.ConfigSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.google.gson.JsonObject;
import java.util.Optional;
import java.util.function.LongSupplier;

/** The changes of {@code values.json}. */
public final class JsonOverrideRepository implements OverrideRepository, OverrideEditor {
    /** The values file, read again when it changes. */
    private final ReloadingConfig<ValuesModel, ValueOverrides> config;

    /** Writes the changes commands make. */
    private final ValuesFile file;

    /**
     * Reads {@code source}, looking at it no more often than {@code clock} allows, and writes
     * changes to {@code file}.
     */
    public JsonOverrideRepository(
            ConfigSource<ValuesModel> source, ValuesFile file, LongSupplier clock) {
        this.config =
                new ReloadingConfig<>(source, ValuesModel::toOverrides, ValueOverrides.NONE, clock);
        this.file = file;
    }

    /** The pack's current changes. */
    @Override
    public ValueOverrides get() {
        return config.get();
    }

    /** Writes one change to the values file. */
    @Override
    public Optional<Failure> change(String itemId, Optional<Long> value) {
        try {
            JsonObject root = file.read();
            JsonObject values = root.getAsJsonObject("values");
            value.ifPresentOrElse(
                    copper -> values.addProperty(itemId, copper), () -> values.remove(itemId));
            file.write(root);
            return Optional.empty();
        } catch (ConfigException ex) {
            Constants.Mod.LOG.error("Could not change the value of {}", itemId, ex);
            return Failure.of(Enums.FailureReason.BROKEN);
        }
    }
}
