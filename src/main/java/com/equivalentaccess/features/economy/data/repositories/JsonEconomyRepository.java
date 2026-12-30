package com.equivalentaccess.features.economy.data.repositories;

import com.equivalentaccess.features.economy.data.models.EconomyModel;
import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.domain.entities.MoneyEntity;
import com.equivalentaccess.features.economy.domain.repositories.EconomyRepository;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;

/**
 * The coins of {@code economy/settings.json} with what the world says a sale pays; a file that is
 * wrong keeps the last good coins.
 */
public final class JsonEconomyRepository implements EconomyRepository {
    /** The economy file, read again when it changes. */
    private final ReloadingConfigCache<EconomyModel, MoneyEntity> money;

    /** What a sale pays, in percent of the buy price. */
    private final IntSupplier sellPercent;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonEconomyRepository(
            ConfigDataSource<EconomyModel> source, LongSupplier clock, IntSupplier sellPercent) {
        this.money =
                new ReloadingConfigCache<>(source, EconomyModel::money, MoneyEntity.DEFAULT, clock);
        this.sellPercent = sellPercent;
    }

    /** The world's percentage with the coins of the last good read. */
    @Override
    public EconomySettingsEntity get() {
        return new EconomySettingsEntity(sellPercent.getAsInt(), money.get());
    }
}
