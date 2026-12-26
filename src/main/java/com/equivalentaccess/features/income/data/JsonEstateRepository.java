package com.equivalentaccess.features.income.data;

import com.equivalentaccess.features.income.domain.EstateConfig;
import com.equivalentaccess.features.income.domain.Holding;
import com.equivalentaccess.features.income.domain.HoldingRepository;
import com.equivalentaccess.features.income.domain.IncomeSettings;
import com.equivalentaccess.features.income.domain.IncomeSettingsRepository;
import com.equivalentaccess.shared.config.ConfigSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.function.LongSupplier;

/** The holdings and settings of {@code estate.json}. */
public final class JsonEstateRepository implements HoldingRepository, IncomeSettingsRepository {
    /** The estate file, read again when it changes. */
    private final ReloadingConfig<EstateModel, EstateConfig> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonEstateRepository(ConfigSource<EstateModel> source, LongSupplier clock) {
        this.config =
                new ReloadingConfig<>(
                        source,
                        EstateModel::toEntity,
                        EstateModel.fromJson(new JsonObject()).toEntity(),
                        clock);
    }

    /** The holdings of the last good read. */
    @Override
    public List<Holding> all() {
        return config.get().holdings();
    }

    /** The settings of the last good read. */
    @Override
    public IncomeSettings get() {
        return config.get().settings();
    }
}
