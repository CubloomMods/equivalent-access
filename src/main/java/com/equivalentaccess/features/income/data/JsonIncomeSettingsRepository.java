package com.equivalentaccess.features.income.data;

import com.equivalentaccess.features.income.domain.IncomeSettings;
import com.equivalentaccess.features.income.domain.IncomeSettingsRepository;
import com.equivalentaccess.shared.config.ConfigSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.google.gson.JsonObject;
import java.util.function.LongSupplier;

/** The settings of {@code income.json}. */
public final class JsonIncomeSettingsRepository implements IncomeSettingsRepository {
    /** The income file, read again when it changes. */
    private final ReloadingConfig<IncomeSettingsModel, IncomeSettings> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonIncomeSettingsRepository(
            ConfigSource<IncomeSettingsModel> source, LongSupplier clock) {
        this.config =
                new ReloadingConfig<>(
                        source,
                        IncomeSettingsModel::toEntity,
                        IncomeSettingsModel.fromJson(new JsonObject()).toEntity(),
                        clock);
    }

    /** The settings of the last good read. */
    @Override
    public IncomeSettings get() {
        return config.get();
    }
}
