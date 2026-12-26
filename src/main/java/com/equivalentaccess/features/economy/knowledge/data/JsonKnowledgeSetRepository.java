package com.equivalentaccess.features.economy.knowledge.data;

import com.equivalentaccess.features.economy.knowledge.domain.KnowledgeSetRepository;
import com.equivalentaccess.shared.config.ConfigSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.LongSupplier;

/** The sets of {@code knowledge_sets.json}. */
public final class JsonKnowledgeSetRepository implements KnowledgeSetRepository {
    /** The knowledge set file, read again when it changes. */
    private final ReloadingConfig<KnowledgeSetsModel, Map<String, List<String>>> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonKnowledgeSetRepository(ConfigSource<KnowledgeSetsModel> source, LongSupplier clock) {
        this.config = new ReloadingConfig<>(source, KnowledgeSetsModel::toEntity, Map.of(), clock);
    }

    /** The entries of the last good read. */
    @Override
    public Optional<List<String>> entries(String setId) {
        return Optional.ofNullable(config.get().get(setId));
    }

    /** Set ids of the last good read. */
    @Override
    public Set<String> ids() {
        return config.get().keySet();
    }
}
