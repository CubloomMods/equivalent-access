package com.equivalentaccess.features.chronicle.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.chronicle.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.StoryRepository;
import com.equivalentaccess.features.chronicle.domain.services.StoryStoresService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link GrantStoryUseCase}. */
class GrantStoryUseCaseTest {

    /** What the player owns. */
    private final FakeChronicle chronicle = new FakeChronicle();

    /** Stores capped at an hour. */
    private final StoryStoresService stores =
            new StoryStoresService(() -> new IncomeSettingsEntity(0, 60));

    /** One story to grant. */
    private final StoryRepository stories =
            () -> List.of(new StoryEntity("g", "G", "i", 100, 60, 2));

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Keepsakes are quest rewards. */
        @Test
        void executeAddsAKnownStoryForFree() {
            new GrantStoryUseCase(stories, stores)
                    .execute(new GrantStoryParams("g", chronicle, 1_200));

            assertEquals(1, chronicle.owned("g"));
            assertEquals(List.of(1), chronicle.added);
        }

        /** The keepsake is kept for when the pack allows more. */
        @Test
        void executeAddsNothingAtTheMaximum() {
            StoryEntity limited =
                    new StoryEntity(
                            "g",
                            "G",
                            "i",
                            100,
                            60,
                            2,
                            List.of(),
                            Optional.empty(),
                            Optional.empty(),
                            Optional.of(1));
            chronicle.add("g", 1);

            assertEquals(
                    Optional.of(Enums.FailureReason.LIMIT_REACHED),
                    new GrantStoryUseCase(() -> List.of(limited), stores)
                            .execute(new GrantStoryParams("g", chronicle, 1_200))
                            .map(Failure::reason));
            assertEquals(1, chronicle.owned("g"));
        }

        /** A keepsake must not back-date the new one's income. */
        @Test
        void executeSettlesTheStoreBeforeTheNumberChanges() {
            new GrantStoryUseCase(stories, stores)
                    .execute(new GrantStoryParams("g", chronicle, 1_200));

            assertEquals(new StoredIncomeEntity(0, 1_200, 60), chronicle.stores.get("g"));
        }

        /** The keepsake must be kept. */
        @Test
        void executeAddsNothingForAnUnknownStory() {
            assertEquals(
                    Optional.of(Enums.FailureReason.NOT_FOUND),
                    new GrantStoryUseCase(stories, stores)
                            .execute(new GrantStoryParams("x", chronicle, 1_200))
                            .map(Failure::reason));
            assertEquals(0, chronicle.totalOwned());
        }
    }
}
