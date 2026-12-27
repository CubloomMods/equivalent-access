package com.equivalentaccess.features.surveyor.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.surveyor.domain.gateways.CompassInventoryGateway;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ReturnCompassUseCase}. */
class ReturnCompassUseCaseTest {
    /** The places carried. */
    private final Set<String> carried = new HashSet<>();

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
                    return carried.add(place);
                }

                /** Removes from the set. */
                @Override
                public void take(String place) {
                    carried.remove(place);
                }
            };

    /** Returns the compass of "p". */
    private Optional<Enums.FailureReason> giveBack() {
        return new ReturnCompassUseCase()
                .execute(new ReturnCompassParams("p", inventory))
                .map(Failure::reason);
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** A carried compass leaves the inventory. */
        @Test
        void executeRemovesACarriedCompass() {
            carried.add("p");

            assertEquals(Optional.empty(), giveBack());
            assertEquals(Set.of(), carried);
        }

        /** There is nothing to return. */
        @Test
        void executeRefusesACompassThatIsNotCarried() {
            assertEquals(Optional.of(Enums.FailureReason.NOT_FOUND), giveBack());
        }
    }
}
