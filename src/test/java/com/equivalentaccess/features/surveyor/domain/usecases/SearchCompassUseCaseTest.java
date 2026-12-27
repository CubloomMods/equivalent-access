package com.equivalentaccess.features.surveyor.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.CommandAnswerEntity;
import com.equivalentaccess.features.surveyor.domain.entities.CommandFinderEntity;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceFactsEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.StructureSearchGateway;
import com.equivalentaccess.features.surveyor.domain.repositories.OwnedCompassRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SearchCompassUseCase}. */
class SearchCompassUseCaseTest {
    /** What the last search found. */
    private Optional<FoundSpotEntity> last = Optional.empty();

    /** Whether the place spawns where the player is. */
    private boolean here = true;

    /** What the search finds. */
    private Optional<FoundSpotEntity> found = Optional.of(new FoundSpotEntity("x:over", 30, 40));

    /** What a finding command answers. */
    private CommandAnswerEntity answer = CommandAnswerEntity.FAILED;

    /** Owns everything and keeps the last spot. */
    private final OwnedCompassRepository owned =
            new OwnedCompassRepository() {
                /** Always. */
                @Override
                public boolean owns(String place) {
                    return true;
                }

                /** Nothing to add. */
                @Override
                public void add(String place) {}

                /** The kept spot. */
                @Override
                public Optional<FoundSpotEntity> lastFound(String place) {
                    return last;
                }

                /** Keeps the spot. */
                @Override
                public void remember(String place, FoundSpotEntity spot) {
                    last = Optional.of(spot);
                }
            };

    /** A search from the origin that answers as the test set it. */
    private final StructureSearchGateway search =
            new StructureSearchGateway() {
                /** Always the same. */
                @Override
                public String dimension() {
                    return "x:over";
                }

                /** As the test sets it. */
                @Override
                public boolean spawnsHere(List<String> structures) {
                    return here;
                }

                /** The spot the test sets. */
                @Override
                public Optional<FoundSpotEntity> nearest(List<String> structures, int radius) {
                    return found;
                }

                /** The answer the test sets. */
                @Override
                public CommandAnswerEntity ask(CommandFinderEntity finder) {
                    return answer;
                }

                /** The origin. */
                @Override
                public double x() {
                    return 0;
                }

                /** The origin. */
                @Override
                public double z() {
                    return 0;
                }
            };

    /** Uses the compass of a sold place once. */
    private SearchCompassResult use() {
        PlaceEntity place =
                new PlaceEntity("p", List.of("m:a"), Optional.empty(), 1, Optional.empty(), "a");
        return new SearchCompassUseCase()
                .execute(new SearchCompassParams(Optional.of(place), 10, owned, search));
    }

    /** Uses the compass of a place a command finds, sold for these dimensions. */
    private SearchCompassResult command(String... dimensions) {
        PlaceEntity place =
                new PlaceEntity(
                        "s:church",
                        List.of(),
                        Optional.empty(),
                        1,
                        Optional.empty(),
                        "church",
                        PlaceFactsEntity.NONE,
                        Optional.of(new CommandFinderEntity("c", "s:locate", List.of(dimensions))));
        return new SearchCompassUseCase()
                .execute(new SearchCompassParams(Optional.of(place), 10, owned, search));
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** A first find is news, and is remembered. */
        @Test
        void executeReportsANewPlaceWithItsDistance() {
            SearchCompassResult result = use();

            assertEquals(Enums.SearchOutcome.NEW_PLACE, result.outcome());
            assertEquals(50, result.distance());
            assertEquals(found, last);
        }

        /** The same find again is not news. */
        @Test
        void executeReportsTheSamePlaceTheSecondTime() {
            use();

            assertEquals(Enums.SearchOutcome.SAME_PLACE, use().outcome());
        }

        /** Finding nothing keeps the last place. */
        @Test
        void executeKeepsTheLastPlaceWhenNothingIsFound() {
            use();
            Optional<FoundSpotEntity> before = last;
            found = Optional.empty();

            assertEquals(Enums.SearchOutcome.NOTHING, use().outcome());
            assertEquals(before, last);
        }

        /** A village is not searched for in the Nether. */
        @Test
        void executeDoesNotSearchInAnotherDimension() {
            here = false;

            SearchCompassResult result = use();

            assertEquals(Enums.SearchOutcome.OTHER_DIMENSION, result.outcome());
            assertEquals(Optional.empty(), result.spot());
        }

        /** A command's answer turns the needle like any search. */
        @Test
        void executeUsesTheCommandOfAPlace() {
            answer =
                    new CommandAnswerEntity(
                            true,
                            Optional.of(true),
                            Optional.of(3),
                            Optional.of(4),
                            Optional.empty());

            assertEquals(5, command().distance());
        }

        /** A command is not run where its place cannot be. */
        @Test
        void executeKeepsACommandPlaceToItsDimensions() {
            assertEquals(Enums.SearchOutcome.OTHER_DIMENSION, command("x:nether").outcome());
        }

        /** A compass of a removed place points nowhere. */
        @Test
        void executeFindsNothingForAPlaceNoLongerSold() {
            SearchCompassResult result =
                    new SearchCompassUseCase()
                            .execute(new SearchCompassParams(Optional.empty(), 10, owned, search));

            assertEquals(Enums.SearchOutcome.NOTHING, result.outcome());
        }
    }
}
