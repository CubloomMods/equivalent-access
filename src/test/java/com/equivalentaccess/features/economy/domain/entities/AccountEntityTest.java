package com.equivalentaccess.features.economy.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.economy.domain.repositories.AccountRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link AccountEntity}. */
class AccountEntityTest {
    /** The saved balance. */
    private long balance = 100;

    /** How often the balance was saved. */
    private int writes;

    /** The saved learned items. */
    private final Set<String> learned = new HashSet<>();

    /** The saved favourites. */
    private Set<String> favourites = new HashSet<>();

    /** The saved locks. */
    private Set<String> locked = new HashSet<>();

    private final AccountEntity account =
            new AccountEntity(
                    new AccountRepository() {
                        /** The test's money. */
                        @Override
                        public long balance() {
                            return balance;
                        }

                        /** Keeps the balance and counts the save. */
                        @Override
                        public void setBalance(long amount) {
                            balance = amount;
                            writes++;
                        }

                        /** The test's learned items. */
                        @Override
                        public Set<String> learned() {
                            return learned;
                        }

                        /** Adds them and counts the save. */
                        @Override
                        public void addLearned(Set<String> itemIds) {
                            learned.addAll(itemIds);
                            writes++;
                        }

                        /** The test's pins. */
                        @Override
                        public Set<String> favourites() {
                            return favourites;
                        }

                        /** Keeps the pins and counts the save. */
                        @Override
                        public void setFavourites(Set<String> itemIds) {
                            favourites = itemIds;
                        }

                        /** The test's locks. */
                        @Override
                        public Set<String> locked() {
                            return locked;
                        }

                        /** Keeps the locks and counts the save. */
                        @Override
                        public void setLocked(Set<String> itemIds) {
                            locked = itemIds;
                        }
                    });

    /** Cases for {@code tryCharge()}. */
    @Nested
    @DisplayName("Method tryCharge() behaves correctly")
    class TryCharge {
        /** Spending the whole balance leaves nothing. */
        @Test
        void tryChargeTakesExactlyWhatIsHeld() {
            assertTrue(account.tryCharge(100));
            assertEquals(0, account.balance());
        }

        /** Spending more than is held is refused and takes nothing. */
        @Test
        void tryChargeAboveTheBalanceChangesNothing() {
            assertFalse(account.tryCharge(101));
            assertEquals(100, balance);
            assertEquals(0, writes);
        }

        /** A charge of zero or less succeeds and saves nothing. */
        @Test
        void tryChargeOfNothingSucceedsWithoutWriting() {
            assertTrue(account.tryCharge(0));
            assertTrue(account.tryCharge(-5));
            assertEquals(0, writes);
        }
    }

    /** Cases for {@code add()}. */
    @Nested
    @DisplayName("Method add() behaves correctly")
    class Add {
        /** Paying nothing saves nothing. */
        @Test
        void addOfNothingWritesNothing() {
            assertTrue(account.add(0));
            assertEquals(0, writes);
        }

        /** A payment goes onto the balance. */
        @Test
        void addRaisesTheBalance() {
            assertTrue(account.add(5));
            assertEquals(105, balance);
        }

        /** Taking money away through a payment is refused. */
        @Test
        void addOfANegativeAmountIsRefused() {
            assertFalse(account.add(-1));
            assertEquals(100, balance);
        }

        /** Money that does not all fit is refused whole, not cut to what fits. */
        @Test
        void addBeyondTheLargestAmountAddsNothing() {
            assertFalse(account.add(Long.MAX_VALUE));
            assertEquals(100, balance);
        }

        /** Filling the balance exactly is allowed. */
        @Test
        void addThatJustFitsFillsTheBalance() {
            assertTrue(account.add(Long.MAX_VALUE - 100));
            assertEquals(Long.MAX_VALUE, balance);
        }
    }

    /** Cases for {@code learn()}. */
    @Nested
    @DisplayName("Method learn() behaves correctly")
    class Learn {
        /** An empty list teaches nothing and saves nothing. */
        @Test
        void learnOfNoItemsWritesNothing() {
            assertEquals(0, account.learn(List.of()));
            assertEquals(0, writes);
        }

        /** Repeats and known items are not counted twice. */
        @Test
        void learnCountsOnlyNewItems() {
            assertEquals(2, account.learn(List.of("a:a", "a:b", "a:a")));
            assertEquals(1, account.learn(List.of("a:b", "a:c")));
            assertTrue(account.knows("a:c"));
            assertFalse(account.knows("a:d"));
        }

        /** Teaching what is already known saves nothing. */
        @Test
        void learnOfKnownItemsWritesNothing() {
            account.learn(List.of("a:a"));
            account.learn(List.of("a:a"));
            assertEquals(1, writes);
        }
    }

    /** Cases for {@code toggleFavourite()}. */
    @Nested
    @DisplayName("Method toggleFavourite() behaves correctly")
    class ToggleFavourite {
        /** Pinning a learned item and pinning it again unpins it. */
        @Test
        void toggleFavouriteOfALearnedItemAddsThenRemovesIt() {
            account.learn(List.of("a:a"));

            account.toggleFavourite("a:a");
            assertTrue(account.favourites().contains("a:a"));

            account.toggleFavourite("a:a");
            assertTrue(account.favourites().isEmpty());
        }

        /** An item never learned cannot be pinned. */
        @Test
        void toggleFavouriteOfAnUnlearnedItemChangesNothing() {
            account.toggleFavourite("a:a");

            assertTrue(account.favourites().isEmpty());
        }
    }

    /** Cases for {@code toggleLock()}. */
    @Nested
    @DisplayName("Method toggleLock() behaves correctly")
    class ToggleLock {
        /** Locking needs no learning, and locking again unlocks. */
        @Test
        void toggleLockLocksAnyItemThenUnlocksIt() {
            account.toggleLock("a:a");
            assertTrue(account.locked().contains("a:a"));

            account.toggleLock("a:a");
            assertTrue(account.locked().isEmpty());
        }
    }

    /** Cases for {@code set()}. */
    @Nested
    @DisplayName("Method set() behaves correctly")
    class SetBalance {
        /** Any amount from nothing up replaces the balance. */
        @Test
        void setWithAnAmountReplacesTheBalance() {
            assertTrue(account.set(250));
            assertEquals(250, balance);
            assertTrue(account.set(0));
            assertEquals(0, balance);
        }

        /** A negative balance is refused. */
        @Test
        void setWithANegativeAmountChangesNothing() {
            assertFalse(account.set(-1));
            assertEquals(100, balance);
            assertEquals(0, writes);
        }
    }
}
