package com.equivalentaccess.features.surveyor.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.account.domain.gateways.WalletGateway;
import com.equivalentaccess.features.surveyor.domain.entities.BearingEntity;
import com.equivalentaccess.features.surveyor.domain.entities.LocatorSettingsEntity;
import com.equivalentaccess.features.surveyor.domain.entities.StructureSpotEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.StructureSearchGateway;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link LocateStructureUseCase}. */
class LocateStructureUseCaseTest {
    /** The searcher's copper. */
    private long balance = 1_000;

    /** A wallet over the balance. */
    private final WalletGateway wallet =
            new WalletGateway() {
                /** Takes from the balance when it is enough. */
                @Override
                public boolean tryCharge(long copper) {
                    if (balance < copper) return false;
                    balance -= copper;
                    return true;
                }

                /** Adds to what is kept. */
                @Override
                public boolean add(long copper) {
                    balance += copper;
                    return true;
                }
            };

    /** Whether the game knows the structure. */
    private boolean known = true;

    /** What the search finds. */
    private Optional<StructureSpotEntity> found = Optional.of(new StructureSpotEntity(0, 100));

    /** A search that answers as the test set it. */
    private final StructureSearchGateway search =
            new StructureSearchGateway() {
                /** As the test sets it. */
                @Override
                public boolean knows(String target) {
                    return known;
                }

                /** The spot the test sets. */
                @Override
                public Optional<StructureSpotEntity> nearest(String target, int radiusChunks) {
                    return found;
                }

                /** The searcher stands at the origin. */
                @Override
                public double x() {
                    return 0;
                }

                /** The searcher stands at the origin. */
                @Override
                public double z() {
                    return 0;
                }
            };

    /** Uses the compass once. */
    private LocateStructureResult locate() {
        return new LocateStructureUseCase(() -> new LocatorSettingsEntity(300, 10))
                .execute(new LocateStructureParams("m:s", search, wallet));
    }

    /** Why using it failed, if it did. */
    private Optional<Enums.FailureReason> failure() {
        return locate().failure().map(Failure::reason);
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Only a successful search is paid for. */
        @Test
        void executeChargesAndReturnsTheBearing() {
            assertEquals(Optional.of(new BearingEntity("south", 100)), locate().bearing());
            assertEquals(700, balance);
        }

        /** A broken compass must cost nothing. */
        @Test
        void executeDoesNotChargeForAnUnknownStructure() {
            known = false;

            assertEquals(Optional.of(Enums.FailureReason.BROKEN), failure());
            assertEquals(1_000, balance);
        }

        /** An empty result is not worth paying for. */
        @Test
        void executeDoesNotChargeWhenNothingIsInRange() {
            found = Optional.empty();

            assertEquals(Optional.of(Enums.FailureReason.NOT_FOUND), failure());
            assertEquals(1_000, balance);
        }

        /** The location is what is being sold. */
        @Test
        void executeGivesNoSpotToAPlayerWhoCannotPay() {
            balance = 299;

            assertEquals(Optional.of(Enums.FailureReason.CANNOT_AFFORD), failure());
        }
    }
}
