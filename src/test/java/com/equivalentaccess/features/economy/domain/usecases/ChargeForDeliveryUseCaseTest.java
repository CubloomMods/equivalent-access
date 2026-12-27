package com.equivalentaccess.features.economy.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.domain.gateways.DeliveryGateway;
import com.equivalentaccess.features.economy.domain.gateways.WalletGateway;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ChargeForDeliveryUseCase}. */
class ChargeForDeliveryUseCaseTest {
    /** The buyer's copper. */
    private long balance = 100;

    /** Whether giving coins back works. */
    private boolean refunds = true;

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
                    if (refunds) balance += copper;
                    return refunds;
                }
            };

    /** Charges {@code price} for {@code delivery} and says why it failed. */
    private Optional<Enums.FailureReason> charge(long price, DeliveryGateway delivery) {
        return new ChargeForDeliveryUseCase()
                .execute(new ChargeForDeliveryParams("test", price, wallet, delivery))
                .map(Failure::reason);
    }

    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        @Test
        void executeKeepsThePriceOfADelivery() {
            assertEquals(Optional.empty(), charge(40, Optional::empty));
            assertEquals(60, balance);
        }

        @Test
        void executeSpendsTheWholeBalanceOnAnExactPrice() {
            assertEquals(Optional.empty(), charge(100, Optional::empty));
            assertEquals(0, balance);
        }

        @Test
        void executeSaysWhenADeliveryThrowsAndTheRefundIsRefused() {
            refunds = false;
            assertEquals(
                    Optional.of(Enums.FailureReason.REFUND_FAILED),
                    charge(
                            40,
                            () -> {
                                throw new IllegalStateException("boom");
                            }));
        }

        @Test
        void executeDeliversNothingThePlayerCannotAfford() {
            assertEquals(
                    Optional.of(Enums.FailureReason.CANNOT_AFFORD),
                    charge(
                            101,
                            () -> {
                                throw new AssertionError("delivered");
                            }));
            assertEquals(100, balance);
        }

        @Test
        void executeRefundsAFailedDelivery() {
            assertEquals(
                    Optional.of(Enums.FailureReason.VERIFY_FAILED),
                    charge(40, () -> Failure.of(Enums.FailureReason.VERIFY_FAILED)));
            assertEquals(100, balance);
        }

        @Test
        void executeRefundsADeliveryThatThrows() {
            assertEquals(
                    Optional.of(Enums.FailureReason.COMMAND_FAILED),
                    charge(
                            40,
                            () -> {
                                throw new IllegalStateException("boom");
                            }));
            assertEquals(100, balance);
        }

        @Test
        void executeSaysWhenTheRefundIsRefused() {
            refunds = false;
            assertEquals(
                    Optional.of(Enums.FailureReason.REFUND_FAILED),
                    charge(40, () -> Failure.of(Enums.FailureReason.COMMAND_FAILED)));
            assertEquals(60, balance);
        }
    }
}
