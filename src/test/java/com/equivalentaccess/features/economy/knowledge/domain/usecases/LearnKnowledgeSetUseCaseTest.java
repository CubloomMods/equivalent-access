package com.equivalentaccess.features.economy.knowledge.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.knowledge.domain.repositories.KnowledgeSetRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link LearnKnowledgeSetUseCase}. */
class LearnKnowledgeSetUseCaseTest {
    /** A repository with one set. */
    private final KnowledgeSetRepository sets =
            new KnowledgeSetRepository() {
                /** One set, "a". */
                @Override
                public Optional<List<String>> entries(String setId) {
                    return setId.equals("a") ? Optional.of(List.of("x", "y")) : Optional.empty();
                }

                /** The ids kept. */
                @Override
                public Set<String> ids() {
                    return Set.of("a");
                }
            };

    /** Teaches the set and returns how many items were new. */
    private Optional<Integer> learn(String setId) {
        return new LearnKnowledgeSetUseCase(sets)
                .execute(new LearnKnowledgeSetParams(setId, (id, entries) -> entries.size()));
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** The learner receives what the set names. */
        @Test
        void executeTeachesTheEntriesOfASet() {
            assertEquals(Optional.of(2), learn("a"));
        }

        /** An unknown set differs from one with nothing new. */
        @Test
        void executeReturnsNothingForAnUnknownSet() {
            assertEquals(Optional.empty(), learn("b"));
        }
    }
}
