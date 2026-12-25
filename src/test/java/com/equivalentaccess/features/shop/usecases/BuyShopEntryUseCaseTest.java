package com.equivalentaccess.features.shop.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.CommandFailedException;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.condition.domain.FactSource;
import com.equivalentaccess.features.condition.domain.Requirement;
import com.equivalentaccess.features.condition.domain.StatRequirement;
import com.equivalentaccess.features.shop.domain.CommandRunner;
import com.equivalentaccess.features.shop.domain.FixedPrice;
import com.equivalentaccess.features.shop.domain.Goods;
import com.equivalentaccess.features.shop.domain.PurchaseRecords;
import com.equivalentaccess.features.shop.domain.Shop;
import com.equivalentaccess.features.shop.domain.ShopEntry;
import com.equivalentaccess.features.shop.domain.ShopRepository;
import com.equivalentaccess.shared.economy.Wallet;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class BuyShopEntryUseCaseTest {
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

    private final List<String> ran = new ArrayList<>();
    private final List<String> given = new ArrayList<>();
    private final Map<String, Integer> counts = new HashMap<>();
    private String failOn = "";
    private boolean exists = true;

    private final PurchaseRecords records =
            new PurchaseRecords() {
                @Override
                public int bought(String shopId, String entryId) {
                    return counts.getOrDefault(entryId, 0);
                }

                @Override
                public void record(String shopId, String entryId) {
                    counts.merge(entryId, 1, Integer::sum);
                }
            };
    private final Goods goods =
            new Goods() {
                @Override
                public boolean exists(ShopEntry entry) {
                    return exists;
                }

                @Override
                public void give(ShopEntry entry) {
                    given.add(entry.id());
                }
            };
    private final CommandRunner runner =
            command -> {
                if (command.equals(failOn)) throw new CommandFailedException("boom");
                ran.add(command);
            };

    private static ShopEntry entry(
            String id,
            long price,
            int limit,
            List<String> commands,
            List<Requirement> requires,
            List<Requirement> verify) {
        return new ShopEntry(
                id,
                "c",
                id,
                "",
                new FixedPrice(price),
                "{}",
                requires,
                limit,
                commands,
                List.of(),
                verify);
    }

    private static ShopRepository shops(ShopEntry... entries) {
        Shop shop = new Shop("s", "S", "i", 1, Map.of(), List.of(), List.of(entries));
        return () -> List.of(shop);
    }

    private static final class NoFacts implements FactSource {
        @Override
        public java.util.OptionalDouble number(String factId) {
            return java.util.OptionalDouble.empty();
        }

        @Override
        public Set<String> values(String factId) {
            return Set.of();
        }

        @Override
        public BigInteger stat(String stat) {
            return BigInteger.TEN;
        }

        @Override
        public String describeStat(String stat, long value) {
            return value + " " + stat;
        }

        @Override
        public String describeStatBrief(String stat, long value) {
            return value + stat;
        }
    }

    private Optional<Enums.FailureReason> buy(ShopEntry entry) {
        return new BuyShopEntryUseCase(shops(entry))
                .execute(params(entry.id()))
                .failure()
                .map(Failure::reason);
    }

    private BuyShopEntryParams params(String entryId) {
        return new BuyShopEntryParams(
                "s",
                entryId,
                s -> new NoFacts(),
                s -> new NoFacts(),
                wallet,
                records,
                goods,
                runner);
    }

    private static ShopEntry item(long price, int limit) {
        return entry("e", price, limit, List.of(), List.of(), List.of());
    }

    private static ShopEntry commands(String... commands) {
        return entry("e", 300, 1, List.of(commands), List.of(), List.of());
    }

    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        @Test
        void executeChargesAndGivesAnItemEntry() {
            assertEquals(Optional.empty(), buy(item(300, 0)));
            assertEquals(700, balance);
            assertEquals(List.of("e"), given);
            assertTrue(counts.isEmpty());
        }

        @Test
        void executeRunsCommandsInOrderWithoutGivingAnItem() {
            assertEquals(Optional.empty(), buy(commands("first", "second")));
            assertEquals(List.of("first", "second"), ran);
            assertTrue(given.isEmpty());
            assertEquals(1, counts.get("e"));
        }

        @Test
        void executeReportsAnUnknownEntry() {
            BuyShopEntryResult result = new BuyShopEntryUseCase(shops()).execute(params("nothing"));

            assertEquals(Optional.empty(), result.entry());
            assertEquals(Enums.FailureReason.NOT_FOUND, result.failure().orElseThrow().reason());
        }

        @Test
        void executeDoesNotChargeForAStackTheGameDoesNotKnow() {
            exists = false;

            assertEquals(Optional.of(Enums.FailureReason.BROKEN), buy(item(300, 0)));
            assertEquals(1_000, balance);
        }

        @Test
        void executeRefusesALockedEntryBeforeTheLimitAndThePrice() {
            counts.put("e", 1);
            balance = 0;
            ShopEntry locked =
                    entry("e", 5, 1, List.of(), List.of(new StatRequirement("emc", 11)), List.of());

            assertEquals(Optional.of(Enums.FailureReason.LOCKED), buy(locked));
        }

        @Test
        void executeRefusesAnEntryAtItsLimitBeforeThePrice() {
            counts.put("e", 1);
            balance = 0;

            assertEquals(Optional.of(Enums.FailureReason.LIMIT_REACHED), buy(item(5, 1)));
        }

        @Test
        void executeLeavesAPlayerWhoCannotAffordItUncharged() {
            assertEquals(Optional.of(Enums.FailureReason.CANNOT_AFFORD), buy(item(1_001, 0)));
            assertEquals(1_000, balance);
            assertTrue(given.isEmpty());
        }

        @Test
        void executeRefundsAFailedCommandAndStopsTheRest() {
            failOn = "second";

            assertEquals(
                    Optional.of(Enums.FailureReason.COMMAND_FAILED),
                    buy(commands("first", "second", "third")));
            assertEquals(1_000, balance);
            assertEquals(List.of("first"), ran);
            assertTrue(counts.isEmpty());
        }

        @Test
        void executeRefundsCommandsThatDidNotTakeEffect() {
            ShopEntry unverified =
                    entry(
                            "e",
                            300,
                            1,
                            List.of("first"),
                            List.of(),
                            List.of(new StatRequirement("emc", 11)));

            assertEquals(Optional.of(Enums.FailureReason.VERIFY_FAILED), buy(unverified));
            assertEquals(1_000, balance);
            assertTrue(counts.isEmpty());
        }

        @Test
        void executeGivesAFreeEntryWithNoBalance() {
            balance = 0;

            assertEquals(Optional.empty(), buy(item(0, 0)));
        }
    }
}
