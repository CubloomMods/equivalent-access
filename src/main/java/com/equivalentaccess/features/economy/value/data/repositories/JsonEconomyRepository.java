package com.equivalentaccess.features.economy.value.data.repositories;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.value.data.models.EconomyModel;
import com.equivalentaccess.features.economy.value.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.value.domain.repositories.EconomyRepository;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import java.util.function.LongSupplier;

/** The settings of {@code economy.json}; a file that is wrong keeps the last good settings. */
public final class JsonEconomyRepository implements EconomyRepository {
    /** The economy file, read again when it changes. */
    private final ReloadingConfigCache<EconomyModel, EconomySettingsEntity> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonEconomyRepository(ConfigDataSource<EconomyModel> source, LongSupplier clock) {
        this.config =
                new ReloadingConfigCache<>(
                        source,
                        EconomyModel::toEntity,
                        new EconomySettingsEntity(
                                Constants.Value.DEFAULT_BUY_PERCENT,
                                Constants.Value.DEFAULT_SELL_PERCENT),
                        clock);
    }

    /** The settings of the last good read. */
    @Override
    public EconomySettingsEntity get() {
        return config.get();
    }
}
