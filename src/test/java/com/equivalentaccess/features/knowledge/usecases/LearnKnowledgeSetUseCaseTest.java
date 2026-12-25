package com.equivalentaccess.features.knowledge.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.knowledge.domain.KnowledgeSetRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class LearnKnowledgeSetUseCaseTest {
    private final KnowledgeSetRepository sets =
            new KnowledgeSetRepository() {
                @Override
                public Optional<List<String>> entries(String setId) {
                    return setId.equals("a") ? Optional.of(List.of("x", "y")) : Optional.empty();
                }

                @Override
                public Set<String> ids() {
                    return Set.of("a");
                }
            };

    private Optional<Integer> learn(String setId) {
        return new LearnKnowledgeSetUseCase(sets)
                .execute(new LearnKnowledgeSetParams(setId, (id, entries) -> entries.size()));
    }

    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        @Test
        void executeTeachesTheEntriesOfASet() {
            assertEquals(Optional.of(2), learn("a"));
        }

        @Test
        void executeReturnsNothingForAnUnknownSet() {
            assertEquals(Optional.empty(), learn("b"));
        }
    }
}
