package com.equivalentaccess.features.value.data;

import com.equivalentaccess.features.value.domain.ValueRepository;
import com.equivalentaccess.shared.config.ConfigSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import java.util.Map;
import java.util.function.LongSupplier;

/** The values of {@code values.json}. */
public final class JsonValueRepository implements ValueRepository {
    private final ReloadingConfig<ValuesModel, Map<String, Long>> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonValueRepository(ConfigSource<ValuesModel> source, LongSupplier clock) {
        this.config = new ReloadingConfig<>(source, ValuesModel::values, Map.of(), clock);
    }

    /** The values of the last good read. */
    @Override
    public Map<String, Long> all() {
        return config.get();
    }
}
