package com.equivalentaccess.features.economy.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums.FailureReason;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.domain.entities.AccountEntity;
import com.equivalentaccess.features.economy.domain.repositories.AccountRepository;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PayUseCase}. */
class PayUseCaseTest {
    /** An account that holds only a balance. */
    private static final class Money implements AccountRepository {
        /** The coins. */
        private long balance;

        /** Holds {@code balance}. */
        private Money(long balance) {
            this.balance = balance;
        }

        /** The coins. */
        @Override
        public long balance() {
            return balance;
        }

        /** Keeps the coins. */
        @Override
        public void setBalance(long amount) {
            balance = amount;
        }

        /** Nothing is learned. */
        @Override
        public Set<String> learned() {
            return Set.of();
        }

        /** Not used by paying. */
        @Override
        public void addLearned(Set<String> itemIds) {}

        /** Nothing is pinned. */
        @Override
        public Set<String> favourites() {
            return Set.of();
        }

        /** Not used by paying. */
        @Override
        public void setFavourites(Set<String> itemIds) {}

        /** Nothing is locked. */
        @Override
        public Set<String> locked() {
            return Set.of();
        }

        /** Not used by paying. */
        @Override
        public void setLocked(Set<String> itemIds) {}
    }

    /** Sends {@code amount} from one to the other. */
    private static Optional<Failure> pay(Money from, Money to, boolean self, long amount) {
        return new PayUseCase()
                .execute(
                        new PayParams(
                                new AccountEntity(from), new AccountEntity(to), self, amount));
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** The coins move and none are made. */
        @Test
        void executeWithEnoughCoinsMovesThem() {
            Money from = new Money(100);
            Money to = new Money(5);

            assertEquals(Optional.empty(), pay(from, to, false, 100));
            assertEquals(0, from.balance);
            assertEquals(105, to.balance);
        }

        /** More than the sender has, nothing or less, and oneself are refused. */
        @Test
        void executeWithARefusedPaymentChangesNothing() {
            Money from = new Money(100);
            Money to = new Money(5);

            assertEquals(Failure.of(FailureReason.CANNOT_AFFORD), pay(from, to, false, 101));
            assertEquals(Failure.of(FailureReason.NOT_ALLOWED), pay(from, to, false, 0));
            assertEquals(Failure.of(FailureReason.NOT_ALLOWED), pay(from, to, false, -5));
            assertEquals(Failure.of(FailureReason.NOT_ALLOWED), pay(from, from, true, 10));
            assertEquals(100, from.balance);
            assertEquals(5, to.balance);
        }

        /** A payment that fills the other balance exactly is allowed. */
        @Test
        void executeThatJustFitsFillsTheReceiver() {
            Money from = new Money(100);
            Money to = new Money(Long.MAX_VALUE - 2);

            assertEquals(Optional.empty(), pay(from, to, false, 2));
            assertEquals(Long.MAX_VALUE, to.balance);
        }

        /** Coins that would not fit in the other balance stay with the sender. */
        @Test
        void executeWithAFullReceiverKeepsTheCoins() {
            Money from = new Money(100);
            Money to = new Money(Long.MAX_VALUE - 1);

            assertEquals(Failure.of(FailureReason.NO_ROOM), pay(from, to, false, 2));
            assertEquals(100, from.balance);
        }
    }
}
