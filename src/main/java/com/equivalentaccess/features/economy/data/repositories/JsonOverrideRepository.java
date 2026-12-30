package com.equivalentaccess.features.economy.data.repositories;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.data.datasources.ValuesFileDataSource;
import com.equivalentaccess.features.economy.data.models.ValuesFileModel;
import com.equivalentaccess.features.economy.data.models.ValuesModel;
import com.equivalentaccess.features.economy.domain.entities.ValueEntryEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.features.economy.domain.repositories.OverrideRepository;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

/** The changes of the values files. */
public final class JsonOverrideRepository implements OverrideRepository {
    /** The values file, read again when it changes. */
    private final ReloadingConfigCache<ValuesModel, ValueOverridesEntity> config;

    /** Writes the changes commands make. */
    private final ValuesFileDataSource file;

    /**
     * Reads {@code source}, looking at it no more often than {@code clock} allows, and writes
     * changes to {@code file}.
     */
    public JsonOverrideRepository(
            ConfigDataSource<ValuesModel> source, ValuesFileDataSource file, LongSupplier clock) {
        this.config =
                new ReloadingConfigCache<>(
                        source, ValuesModel::toOverrides, ValueOverridesEntity.NONE, clock);
        this.file = file;
    }

    /** The pack's current changes. */
    @Override
    public ValueOverridesEntity get() {
        return config.get();
    }

    /** The config file that has the entry and wins; broken ones have none. */
    @Override
    public Optional<String> fileOf(String key) {
        try {
            return holding(key).keySet().stream().reduce((lower, upper) -> upper).map(file::label);
        } catch (ConfigException ex) {
            return Optional.empty();
        }
    }

    /**
     * Writes a value beside what the entry teaches, in the file that has the entry, or takes the
     * whole entry out of every file when empty.
     */
    @Override
    public Optional<Failure> change(String itemId, Optional<Long> value) {
        ValueEntryEntity known = known(itemId);
        boolean saysMore = known.learns().isPresent() || !known.rules().isEmpty();
        if (value.isPresent()) {
            return rewrite(itemId, model -> model.setValue(itemId, value.get(), saysMore));
        }
        try {
            for (Map.Entry<Path, ValuesFileModel> held : holding(itemId).entrySet()) {
                held.getValue().remove(itemId);
                file.write(held.getKey(), held.getValue());
            }
            return Optional.empty();
        } catch (ConfigException ex) {
            return broken(itemId, ex);
        }
    }

    /** Writes what a sale teaches, keeping the entry's value. */
    @Override
    public Optional<Failure> teach(String itemId, Optional<String> target) {
        return rewrite(itemId, model -> model.setLearns(itemId, target, known(itemId).value()));
    }

    /** What every layer together says of the item. */
    private ValueEntryEntity known(String itemId) {
        return get().items().getOrDefault(itemId, ValueEntryEntity.EMPTY);
    }

    /**
     * The config files that have the entry, the one that wins last. A broken file of the folder is
     * skipped, as it is when the values are loaded.
     *
     * @throws ConfigException when the folder or the values file cannot be read
     */
    private Map<Path, ValuesFileModel> holding(String key) throws ConfigException {
        Map<Path, ValuesFileModel> found = new LinkedHashMap<>();
        for (Path path : file.files()) {
            try {
                ValuesFileModel model = file.read(path);
                if (model.has(key)) found.put(path, model);
            } catch (ConfigException ex) {
                if (path.equals(file.main())) throw ex;
                Constants.Mod.LOG.warn("Could not look into {}", path, ex);
            }
        }
        return found;
    }

    /**
     * Edits the file that has the entry, else the values file, and writes it back; a broken file is
     * left alone.
     */
    private Optional<Failure> rewrite(String itemId, Consumer<ValuesFileModel> edit) {
        try {
            Path path =
                    holding(itemId).keySet().stream()
                            .reduce((lower, upper) -> upper)
                            .orElseGet(file::main);
            ValuesFileModel model = file.read(path);
            edit.accept(model);
            file.write(path, model);
            return Optional.empty();
        } catch (ConfigException ex) {
            return broken(itemId, ex);
        }
    }

    /** Logs why nothing was changed. */
    private static Optional<Failure> broken(String itemId, ConfigException ex) {
        Constants.Mod.LOG.error("Could not change the entry of {}", itemId, ex);
        return Failure.of(Enums.FailureReason.BROKEN);
    }
}
