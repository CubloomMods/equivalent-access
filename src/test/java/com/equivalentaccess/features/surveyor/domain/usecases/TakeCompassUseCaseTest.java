package com.equivalentaccess.features.surveyor.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.CompassInventoryGateway;
import com.equivalentaccess.features.surveyor.domain.repositories.OwnedCompassRepository;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link TakeCompassUseCase}. */
class TakeCompassUseCaseTest {
    /** The places bought. */
    private final Set<String> bought = new HashSet<>();

    /** The places carried. */
    private final Set<String> carried = new HashSet<>();

    /** Whether the inventory takes one more. */
    private boolean room = true;

    /** Purchases over the set above. */
    private final OwnedCompassRepository owned =
            new OwnedCompassRepository() {
                /** Whether it is in the set. */
                @Override
                public boolean owns(String place) {
                    return bought.contains(place);
                }

                /** Adds to the set. */
                @Override
                public void add(String place) {
                    bought.add(place);
                }

                /** Nothing is ever found here. */
                @Override
                public Optional<FoundSpotEntity> lastFound(String place) {
                    return Optional.empty();
                }

                /** Nothing is kept. */
                @Override
                public void remember(String place, FoundSpotEntity spot) {}
            };

    /** An inventory over the set above. */
    private final CompassInventoryGateway inventory =
            new CompassInventoryGateway() {
                /** Whether it is in the set. */
                @Override
                public boolean carries(String place) {
                    return carried.contains(place);
                }

                /** Adds when there is room. */
                @Override
                public boolean give(String place) {
                    return room && carried.add(place);
                }

                /** Removes from the set. */
                @Override
                public void take(String place) {
                    carried.remove(place);
                }
            };

    /** Takes out the compass of "p". */
    private Optional<Enums.FailureReason> takeOut() {
        return new TakeCompassUseCase()
                .execute(new TakeCompassParams("p", owned, inventory))
                .map(Failure::reason);
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** An owned compass lands in the inventory. */
        @Test
        void executeGivesAnOwnedCompass() {
            bought.add("p");

            assertEquals(Optional.empty(), takeOut());
            assertEquals(Set.of("p"), carried);
        }

        /** A client cannot ask for what was not bought. */
        @Test
        void executeRefusesACompassNeverBought() {
            assertEquals(Optional.of(Enums.FailureReason.NOT_ALLOWED), takeOut());
            assertEquals(Set.of(), carried);
        }

        /** There is one of each at a time. */
        @Test
        void executeRefusesASecondCopy() {
            bought.add("p");
            carried.add("p");

            assertEquals(Optional.of(Enums.FailureReason.LIMIT_REACHED), takeOut());
        }

        /** A full inventory keeps it in the Codex. */
        @Test
        void executeSaysWhenThereIsNoRoom() {
            bought.add("p");
            room = false;

            assertEquals(Optional.of(Enums.FailureReason.NO_ROOM), takeOut());
        }
    }
}
