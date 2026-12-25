package com.equivalentaccess.features.value.data;

import com.equivalentaccess.features.value.domain.OverrideRepository;
import com.equivalentaccess.features.value.domain.ValueOverrides;
import com.equivalentaccess.shared.config.ConfigSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import java.util.function.LongSupplier;

/** The changes of {@code values.json}. */
public final class JsonOverrideRepository implements OverrideRepository {
    private final ReloadingConfig<ValuesModel, ValueOverrides> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonOverrideRepository(ConfigSource<ValuesModel> source, LongSupplier clock) {
        this.config =
                new ReloadingConfig<>(source, ValuesModel::toOverrides, ValueOverrides.NONE, clock);
    }

    @Override
    public ValueOverrides get() {
        return config.get();
    }
}
