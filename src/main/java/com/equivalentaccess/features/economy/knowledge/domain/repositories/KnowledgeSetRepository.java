package com.equivalentaccess.features.economy.knowledge.domain.repositories;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/** The pack's named lists of items to teach. */
public interface KnowledgeSetRepository {
    /** The entries of a set as written: item ids, or tags with a leading #. */
    Optional<List<String>> entries(String setId);

    /** The ids of every set. */
    Set<String> ids();
}
