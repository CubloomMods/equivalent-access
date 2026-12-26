package com.equivalentaccess.features.income.data;

import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import com.equivalentaccess.shared.config.ConfigSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import java.util.List;
import java.util.function.LongSupplier;

/** The generators of {@code generators.json}. */
public final class JsonGeneratorRepository implements GeneratorRepository {
    /** The generator file, read again when it changes. */
    private final ReloadingConfig<GeneratorsModel, List<Generator>> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonGeneratorRepository(ConfigSource<GeneratorsModel> source, LongSupplier clock) {
        this.config = new ReloadingConfig<>(source, GeneratorsModel::toEntity, List.of(), clock);
    }

    /** The generators of the last good read. */
    @Override
    public List<Generator> all() {
        return config.get();
    }
}
