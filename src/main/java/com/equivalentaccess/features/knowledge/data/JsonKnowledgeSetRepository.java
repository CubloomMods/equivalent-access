package com.equivalentaccess.features.knowledge.data;

import com.equivalentaccess.features.knowledge.domain.KnowledgeSetRepository;
import com.equivalentaccess.shared.config.ReloadingConfig;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** The sets of {@code knowledge_sets.json}. */
public final class JsonKnowledgeSetRepository implements KnowledgeSetRepository {
    private final ReloadingConfig<KnowledgeSetsModel, Map<String, List<String>>> config;

    /** Serves what {@code config} holds. */
    public JsonKnowledgeSetRepository(
            ReloadingConfig<KnowledgeSetsModel, Map<String, List<String>>> config) {
        this.config = config;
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
