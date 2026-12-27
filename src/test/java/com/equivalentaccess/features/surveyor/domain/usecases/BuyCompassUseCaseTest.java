package com.equivalentaccess.features.surveyor.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.domain.gateways.WalletGateway;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.repositories.OwnedCompassRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link BuyCompassUseCase}. */
class BuyCompassUseCaseTest {
    /** The places bought. */
    private final Set<String> bought = new HashSet<>();

    /** The buyer's copper. */
    private long balance = 100;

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

    /** Buys a place of this price, or one that is not sold. */
    private Optional<Enums.FailureReason> buy(Optional<Long> price) {
        Optional<PlaceEntity> place =
                price.map(copper ->
                        new PlaceEntity(
                                "p",
                                List.of("m:a"),
                                Optional.empty(),
                                copper,
                                Optional.empty(),
                                "a"));
        return new BuyCompassUseCase()
                .execute(new BuyCompassParams(place, owned, wallet))
                .map(Failure::reason);
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** A sale takes the price and is remembered. */
        @Test
        void executeChargesAndRecordsTheCompass() {
            assertEquals(Optional.empty(), buy(Optional.of(40L)));
            assertEquals(60, balance);
            assertEquals(Set.of("p"), bought);
        }

        /** A compass is paid for once. */
        @Test
        void executeDoesNotChargeForAnOwnedCompass() {
            bought.add("p");

            assertEquals(Optional.of(Enums.FailureReason.LIMIT_REACHED), buy(Optional.of(40L)));
            assertEquals(100, balance);
        }

        /** Nothing is given to someone who cannot pay. */
        @Test
        void executeRecordsNothingWhenTheCoinsAreShort() {
            assertEquals(Optional.of(Enums.FailureReason.CANNOT_AFFORD), buy(Optional.of(101L)));
            assertEquals(Set.of(), bought);
        }

        /** A place the pack does not sell costs nothing. */
        @Test
        void executeRefusesAPlaceThatIsNotSold() {
            assertEquals(Optional.of(Enums.FailureReason.NOT_FOUND), buy(Optional.empty()));
            assertEquals(100, balance);
        }
    }
}
