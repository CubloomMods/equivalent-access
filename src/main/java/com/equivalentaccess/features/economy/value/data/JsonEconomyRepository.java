package com.equivalentaccess.features.economy.value.data;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.value.domain.EconomyRepository;
import com.equivalentaccess.features.economy.value.domain.EconomySettings;
import com.equivalentaccess.shared.config.ConfigSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import java.util.function.LongSupplier;

/** The settings of {@code economy.json}; a file that is wrong keeps the last good settings. */
public final class JsonEconomyRepository implements EconomyRepository {
    /** The economy file, read again when it changes. */
    private final ReloadingConfig<EconomyModel, EconomySettings> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonEconomyRepository(ConfigSource<EconomyModel> source, LongSupplier clock) {
        this.config =
                new ReloadingConfig<>(
                        source,
                        EconomyModel::toEntity,
                        new EconomySettings(
                                Constants.Value.DEFAULT_BUY_PERCENT,
                                Constants.Value.DEFAULT_SELL_PERCENT),
                        clock);
    }

    /** The settings of the last good read. */
    @Override
    public EconomySettings get() {
        return config.get();
    }
}
