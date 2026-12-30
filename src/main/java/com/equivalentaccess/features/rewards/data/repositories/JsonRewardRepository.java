package com.equivalentaccess.features.rewards.data.repositories;

import com.equivalentaccess.features.rewards.data.models.RewardSetModel;
import com.equivalentaccess.features.rewards.domain.entities.RewardSetEntity;
import com.equivalentaccess.features.rewards.domain.repositories.RewardRepository;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.google.gson.JsonObject;
import java.util.function.LongSupplier;

/** The rewards of {@code rewards/rewards.json}. */
public final class JsonRewardRepository implements RewardRepository {
    /** The reward file, read again when it changes. */
    private final ReloadingConfigCache<RewardSetModel, RewardSetEntity> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonRewardRepository(ConfigDataSource<RewardSetModel> source, LongSupplier clock) {
        this.config =
                new ReloadingConfigCache<>(
                        source,
                        RewardSetModel::toEntity,
                        RewardSetModel.fromJson(new JsonObject()).toEntity(),
                        clock);
    }

    /** The rewards of the last good read. */
    @Override
    public RewardSetEntity current() {
        return config.get();
    }
}
