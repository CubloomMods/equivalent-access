package com.equivalentaccess.features.surveyor.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.CommandFinderEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceFactsEntity;
import com.equivalentaccess.features.surveyor.domain.entities.SearchProgressEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.RunningSearchGateway;
import com.equivalentaccess.features.surveyor.domain.gateways.StructureSearchGateway;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link BeginSearchUseCase}. */
class BeginSearchUseCaseTest {
    /** Whether the place spawns where the player is. */
    private boolean here = true;

    /** The search for structures. */
    private final RunningSearchGateway structures = () -> SearchProgressEntity.PENDING;

    /** The search a command does. */
    private final RunningSearchGateway command = () -> SearchProgressEntity.done(Optional.empty());

    /** A player in x:over. */
    private final StructureSearchGateway search =
            new StructureSearchGateway() {
                /** Always the same. */
                @Override
                public String dimension() {
                    return "x:over";
                }

                /** As the test sets it. */
                @Override
                public boolean spawnsHere(List<String> ids) {
                    return here;
                }

                /** The structure search. */
                @Override
                public RunningSearchGateway nearest(List<String> ids, int rings) {
                    return structures;
                }

                /** The command's search. */
                @Override
                public RunningSearchGateway ask(CommandFinderEntity finder) {
                    return command;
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

    /** Begins a search for a place of structures, or of a command. */
    private BeginSearchResult begin(Optional<CommandFinderEntity> finder, String... dimensions) {
        PlaceEntity place =
                new PlaceEntity(
                        "p",
                        List.of("m:a"),
                        Optional.empty(),
                        1,
                        Optional.empty(),
                        "a",
                        PlaceFactsEntity.NONE,
                        finder,
                        List.of(dimensions));
        return new BeginSearchUseCase()
                .execute(new BeginSearchParams(Optional.of(place), 10, search));
    }

    /** A command place. */
    private static Optional<CommandFinderEntity> commanded() {
        return Optional.of(new CommandFinderEntity("c", "s:r"));
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Structures are searched for by the mod. */
        @Test
        void executeStartsTheStructureSearch() {
            assertEquals(Optional.of(structures), begin(Optional.empty()).running());
        }

        /** A command place runs its command. */
        @Test
        void executeAsksTheCommandOfAPlace() {
            assertEquals(Optional.of(command), begin(commanded()).running());
        }

        /** Nothing is searched in the wrong dimension. */
        @Test
        void executeStartsNothingInAnotherDimension() {
            here = false;

            assertEquals(
                    Optional.of(Enums.SearchOutcome.OTHER_DIMENSION),
                    begin(Optional.empty()).ended());
            assertTrue(begin(commanded(), "x:nether").running().isEmpty());
        }

        /** Named dimensions decide, whatever the biomes say. */
        @Test
        void executeGoesByTheNamedDimensionsOfAPlace() {
            here = false;

            assertEquals(Optional.of(structures), begin(Optional.empty(), "x:over").running());
            here = true;
            assertEquals(
                    Optional.of(Enums.SearchOutcome.OTHER_DIMENSION),
                    begin(Optional.empty(), "x:nether").ended());
        }

        /** A compass of a removed place finds nothing. */
        @Test
        void executeEndsAtOnceForAPlaceNoLongerSold() {
            assertEquals(
                    Optional.of(Enums.SearchOutcome.NOTHING),
                    new BeginSearchUseCase()
                            .execute(new BeginSearchParams(Optional.empty(), 10, search))
                            .ended());
        }
    }
}
