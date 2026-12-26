package com.equivalentaccess.features.economy.knowledge.domain.usecases;

import com.equivalentaccess.features.economy.knowledge.domain.repositories.KnowledgeSetRepository;
import java.util.Optional;

/** Teaches a knowledge set. */
public final class LearnKnowledgeSetUseCase {
    /** The pack's knowledge sets. */
    private final KnowledgeSetRepository sets;

    /** Teaches the sets of {@code sets}. */
    public LearnKnowledgeSetUseCase(KnowledgeSetRepository sets) {
        this.sets = sets;
    }

    /** How many items were new, or empty when the pack has no such set. */
    public Optional<Integer> execute(LearnKnowledgeSetParams params) {
        return sets.entries(params.setId())
                .map(entries -> params.learner().learn(params.setId(), entries));
    }
}
