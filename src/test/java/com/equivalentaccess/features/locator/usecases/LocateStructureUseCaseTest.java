package com.equivalentaccess.features.locator.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.locator.domain.Bearing;
import com.equivalentaccess.features.locator.domain.LocatorSettings;
import com.equivalentaccess.features.locator.domain.StructureSearch;
import com.equivalentaccess.features.locator.domain.StructureSpot;
import com.equivalentaccess.shared.economy.Wallet;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class LocateStructureUseCaseTest {
    private long balance = 1_000;

    private final Wallet wallet =
            new Wallet() {
                @Override
                public boolean tryCharge(long emc) {
                    if (balance < emc) return false;
                    balance -= emc;
                    return true;
                }

                @Override
                public boolean add(long emc) {
                    balance += emc;
                    return true;
                }
            };

    private boolean known = true;
    private Optional<StructureSpot> found = Optional.of(new StructureSpot(0, 100));

    private final StructureSearch search =
            new StructureSearch() {
                @Override
                public boolean knows(String target) {
                    return known;
                }

                @Override
                public Optional<StructureSpot> nearest(String target, int radiusChunks) {
                    return found;
                }

                @Override
                public double x() {
                    return 0;
                }

                @Override
                public double z() {
                    return 0;
                }
            };

    private LocateStructureResult locate() {
        return new LocateStructureUseCase(() -> new LocatorSettings(300, 10))
                .execute(new LocateStructureParams("m:s", search, wallet));
    }

    private Optional<Enums.FailureReason> failure() {
        return locate().failure().map(Failure::reason);
    }

    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        @Test
        void executeChargesAndReturnsTheBearing() {
            assertEquals(Optional.of(new Bearing("south", 100)), locate().bearing());
            assertEquals(700, balance);
        }

        @Test
        void executeDoesNotChargeForAnUnknownStructure() {
            known = false;

            assertEquals(Optional.of(Enums.FailureReason.BROKEN), failure());
            assertEquals(1_000, balance);
        }

        @Test
        void executeDoesNotChargeWhenNothingIsInRange() {
            found = Optional.empty();

            assertEquals(Optional.of(Enums.FailureReason.NOT_FOUND), failure());
            assertEquals(1_000, balance);
        }

        @Test
        void executeGivesNoSpotToAPlayerWhoCannotPay() {
            balance = 299;

            assertEquals(Optional.of(Enums.FailureReason.CANNOT_AFFORD), failure());
        }
    }
}
