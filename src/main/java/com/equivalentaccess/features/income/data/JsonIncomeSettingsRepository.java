package com.equivalentaccess.features.income.data;

import com.equivalentaccess.features.income.domain.IncomeSettings;
import com.equivalentaccess.features.income.domain.IncomeSettingsRepository;
import com.equivalentaccess.shared.config.ReloadingConfig;

/** The settings of {@code income.json}. */
public final class JsonIncomeSettingsRepository implements IncomeSettingsRepository {
    private final ReloadingConfig<IncomeSettingsModel, IncomeSettings> config;

    /** Serves what {@code config} holds. */
    public JsonIncomeSettingsRepository(
            ReloadingConfig<IncomeSettingsModel, IncomeSettings> config) {
        this.config = config;
    }

    /** The settings of the last good read. */
    @Override
    public IncomeSettings get() {
        return config.get();
    }
}
