package com.equivalentaccess.features.chronicle.domain.services;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.chronicle.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryTierEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.ChronicleRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link IncomeRateService}. */
class IncomeRateServiceTest {

    /** The income of one story under test settings. */
    private final IncomeRateService rate =
            new IncomeRateService(
                    () ->
                            List.of(
                                    new StoryEntity(
                                            "g",
                                            "G",
                                            "i",
                                            1,
                                            60,
                                            1,
                                            List.of(
                                                    new StoryTierEntity(
                                                            2,
                                                            100,
                                                            Optional.empty(),
                                                            Optional.empty())),
                                            Optional.empty(),
                                            Optional.empty(),
                                            Optional.empty())),
                    () -> new IncomeSettingsEntity(30, 0));

    /** A chronicle with nothing but what is added to it. */
    private static ChronicleRepository chronicleOwningNothing() {
        return new ChronicleRepository() {
            /** None owned. */
            @Override
            public int owned(String storyId) {
                return 0;
            }

            /** None owned. */
            @Override
            public int totalOwned() {
                return 0;
            }

            /** Not needed here. */
            @Override
            public void add(String storyId, int count) {}

            /** Nothing earned. */
            @Override
            public long earned() {
                return 0;
            }

            /** Not needed here. */
            @Override
            public void addEarned(long amount) {}

            /** No fraction. */
            @Override
            public long carry() {
                return 0;
            }

            /** Not needed here. */
            @Override
            public void setCarry(long amountTicks) {}

            /** Nothing stored. */
            @Override
            public Optional<StoredIncomeEntity> stored(String storyId) {
                return Optional.empty();
            }

            /** Not needed here. */
            @Override
            public void store(String storyId, StoredIncomeEntity stored) {}
        };
    }

    /** Cases for {@code perMinute()}. */
    @Nested
    @DisplayName("Method perMinute() behaves correctly")
    class PerMinuteCalls {
        /** The base income is paid on top of the stories, bonuses included. */
        @Test
        void perMinuteAddsEveryOwnedStoryToTheBase() {
            ChronicleRepository chronicle =
                    new ChronicleRepository() {
                        /** The fixed count. */
                        @Override
                        public int owned(String storyId) {
                            return 2;
                        }

                        /** The fixed total. */
                        @Override
                        public int totalOwned() {
                            return 2;
                        }

                        /** Adds to what is kept. */
                        @Override
                        public void add(String storyId, int count) {}

                        /** Nothing earned. */
                        @Override
                        public long earned() {
                            return 0;
                        }

                        /** Not needed here. */
                        @Override
                        public void addEarned(long amount) {}

                        /** No fraction. */
                        @Override
                        public long carry() {
                            return 0;
                        }

                        /** Not needed here. */
                        @Override
                        public void setCarry(long amountTicks) {}

                        /** Nothing stored. */
                        @Override
                        public Optional<StoredIncomeEntity> stored(String storyId) {
                            return Optional.empty();
                        }

                        /** Not needed here. */
                        @Override
                        public void store(String storyId, StoredIncomeEntity stored) {}
                    };

            assertEquals(270, rate.perMinute(chronicle));
        }

        /** A pack with a huge base income must not wrap around. */
        @Test
        void perMinuteStaysBelowOverflow() {
            IncomeRateService huge =
                    new IncomeRateService(
                            List::of, () -> new IncomeSettingsEntity(Long.MAX_VALUE, 0));

            assertEquals(Constants.Income.MOST_AMOUNT, huge.perMinute(chronicleOwningNothing()));
        }
    }
}
