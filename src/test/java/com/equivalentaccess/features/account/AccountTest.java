package com.equivalentaccess.features.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class AccountTest {
    private long balance = 100;
    private int writes;
    private final Set<String> learned = new HashSet<>();
    private Set<String> favourites = new HashSet<>();
    private Set<String> locked = new HashSet<>();

    private final Account account =
            new Account(
                    new AccountData() {
                        @Override
                        public long balance() {
                            return balance;
                        }

                        @Override
                        public void setBalance(long copper) {
                            balance = copper;
                            writes++;
                        }

                        @Override
                        public Set<String> learned() {
                            return learned;
                        }

                        @Override
                        public void addLearned(Set<String> itemIds) {
                            learned.addAll(itemIds);
                            writes++;
                        }

                        @Override
                        public Set<String> favourites() {
                            return favourites;
                        }

                        @Override
                        public void setFavourites(Set<String> itemIds) {
                            favourites = itemIds;
                        }

                        @Override
                        public Set<String> locked() {
                            return locked;
                        }

                        @Override
                        public void setLocked(Set<String> itemIds) {
                            locked = itemIds;
                        }
                    });

    @Nested
    @DisplayName("Method tryCharge() behaves correctly")
    class TryCharge {
        @Test
        void tryChargeTakesExactlyWhatIsHeld() {
            assertTrue(account.tryCharge(100));
            assertEquals(0, account.balance());
        }

        @Test
        void tryChargeAboveTheBalanceChangesNothing() {
            assertFalse(account.tryCharge(101));
            assertEquals(100, balance);
            assertEquals(0, writes);
        }

        @Test
        void tryChargeOfNothingSucceedsWithoutWriting() {
            assertTrue(account.tryCharge(0));
            assertTrue(account.tryCharge(-5));
            assertEquals(0, writes);
        }
    }

    @Nested
    @DisplayName("Method add() behaves correctly")
    class Add {
        @Test
        void addOfNothingWritesNothing() {
            assertTrue(account.add(0));
            assertEquals(0, writes);
        }

        @Test
        void addRaisesTheBalance() {
            assertTrue(account.add(5));
            assertEquals(105, balance);
        }

        @Test
        void addOfANegativeAmountIsRefused() {
            assertFalse(account.add(-1));
            assertEquals(100, balance);
        }

        @Test
        void addBeyondTheLargestAmountStaysThere() {
            account.add(Long.MAX_VALUE);
            assertEquals(Long.MAX_VALUE, balance);
        }
    }

    @Nested
    @DisplayName("Method learn() behaves correctly")
    class Learn {
        @Test
        void learnOfNoItemsWritesNothing() {
            assertEquals(0, account.learn(List.of()));
            assertEquals(0, writes);
        }

        @Test
        void learnCountsOnlyNewItems() {
            assertEquals(2, account.learn(List.of("a:a", "a:b", "a:a")));
            assertEquals(1, account.learn(List.of("a:b", "a:c")));
            assertTrue(account.knows("a:c"));
            assertFalse(account.knows("a:d"));
        }

        @Test
        void learnOfKnownItemsWritesNothing() {
            account.learn(List.of("a:a"));
            account.learn(List.of("a:a"));
            assertEquals(1, writes);
        }
    }

    @Nested
    @DisplayName("Method toggleFavourite() behaves correctly")
    class ToggleFavourite {
        @Test
        void toggleFavouriteOfALearnedItemAddsThenRemovesIt() {
            account.learn(List.of("a:a"));

            account.toggleFavourite("a:a");
            assertTrue(account.favourites().contains("a:a"));

            account.toggleFavourite("a:a");
            assertTrue(account.favourites().isEmpty());
        }

        @Test
        void toggleFavouriteOfAnUnlearnedItemChangesNothing() {
            account.toggleFavourite("a:a");

            assertTrue(account.favourites().isEmpty());
        }
    }

    @Nested
    @DisplayName("Method toggleLock() behaves correctly")
    class ToggleLock {
        @Test
        void toggleLockLocksAnyItemThenUnlocksIt() {
            account.toggleLock("a:a");
            assertTrue(account.locked().contains("a:a"));

            account.toggleLock("a:a");
            assertTrue(account.locked().isEmpty());
        }
    }
}
