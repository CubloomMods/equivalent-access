package com.equivalentaccess.features.codex.shop.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.CommandFailedException;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.codex.shop.domain.entities.FixedPriceEntity;
import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntity;
import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntryEntity;
import com.equivalentaccess.features.codex.shop.domain.gateways.CommandGateway;
import com.equivalentaccess.features.codex.shop.domain.gateways.GoodsGateway;
import com.equivalentaccess.features.codex.shop.domain.repositories.PurchaseRecordsRepository;
import com.equivalentaccess.features.codex.shop.domain.repositories.ShopRepository;
import com.equivalentaccess.features.economy.account.domain.gateways.WalletGateway;
import com.equivalentaccess.features.economy.condition.domain.entities.NoFacts;
import com.equivalentaccess.features.economy.condition.domain.entities.RequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.StatRequirementEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link BuyShopEntryUseCase}. */
class BuyShopEntryUseCaseTest {
    /** The buyer's copper. */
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
                    if (!refunds) return false;
                    balance += copper;
                    return true;
                }
            };

    /** The commands run. */
    private final List<String> ran = new ArrayList<>();

    /** The entries handed over. */
    private final List<String> given = new ArrayList<>();

    /** How often each entry was bought. */
    private final Map<String, Integer> counts = new HashMap<>();

    /** The command that fails, or none. */
    private String failOn = "";

    /** Whether the entry's stack can be built. */
    private boolean exists = true;

    /** Whether giving coins back works. */
    private boolean refunds = true;

    /** Purchase counts kept in memory. */
    private final PurchaseRecordsRepository records =
            new PurchaseRecordsRepository() {
                /** The count kept. */
                @Override
                public int bought(String shopId, String entryId) {
                    return counts.getOrDefault(entryId, 0);
                }

                /** Counts a purchase. */
                @Override
                public void record(String shopId, String entryId) {
                    counts.merge(entryId, 1, Integer::sum);
                }
            };

    /** Goods that only write down what was handed over. */
    private final GoodsGateway goods =
            new GoodsGateway() {
                /** As the test sets it. */
                @Override
                public boolean exists(ShopEntryEntity entry) {
                    return exists;
                }

                /** Records what was given. */
                @Override
                public void give(ShopEntryEntity entry) {
                    given.add(entry.id());
                }
            };

    /** Runs commands, failing the chosen one. */
    private final CommandGateway runner =
            command -> {
                if (command.equals(failOn)) throw new CommandFailedException("boom");
                ran.add(command);
            };

    /** A shop entry with these settings. */
    private static ShopEntryEntity entry(
            String id,
            long price,
            int limit,
            List<String> commands,
            List<RequirementEntity> requires,
            List<RequirementEntity> verify) {
        return new ShopEntryEntity(
                id,
                Optional.of("c"),
                Optional.of(id),
                Optional.empty(),
                new FixedPriceEntity(price),
                "{}",
                requires,
                limit,
                commands,
                List.of(),
                verify);
    }

    /** A repository holding one shop of these entries. */
    private static ShopRepository shops(ShopEntryEntity... entries) {
        ShopEntity shop = new ShopEntity("s", "S", "i", 1, Map.of(), List.of(), List.of(entries));
        return () -> List.of(shop);
    }

    /** Buys the entry and says why it was refused. */
    private Optional<Enums.FailureReason> buy(ShopEntryEntity entry) {
        return new BuyShopEntryUseCase(shops(entry))
                .execute(params(entry.id()))
                .failure()
                .map(Failure::reason);
    }

    /** The request to buy one entry. */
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

    /** An entry that hands over an item. */
    private static ShopEntryEntity item(long price, int limit) {
        return entry("e", price, limit, List.of(), List.of(), List.of());
    }

    /** An entry that runs commands, once. */
    private static ShopEntryEntity commands(String... commands) {
        return entry("e", 300, 1, List.of(commands), List.of(), List.of());
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** The ordinary purchase. */
        @Test
        void executeChargesAndGivesAnItemEntry() {
            assertEquals(Optional.empty(), buy(item(300, 0)));
            assertEquals(700, balance);
            assertEquals(List.of("e"), given);
            assertTrue(counts.isEmpty());
        }

        /** The stack of a command entry is only its icon. */
        @Test
        void executeRunsTheCommandsInOrderWithTheCorrectParameters() {
            assertEquals(Optional.empty(), buy(commands("first", "second")));
            assertEquals(List.of("first", "second"), ran);
            assertTrue(given.isEmpty());
            assertEquals(1, counts.get("e"));
        }

        /** A client can ask for an entry the pack removed. */
        @Test
        void executeReportsAnUnknownEntry() {
            BuyShopEntryResult result = new BuyShopEntryUseCase(shops()).execute(params("nothing"));

            assertEquals(Optional.empty(), result.entry());
            assertEquals(Enums.FailureReason.NOT_FOUND, result.failure().orElseThrow().reason());
        }

        /** A broken pack entry must cost nothing. */
        @Test
        void executeDoesNotChargeForAStackTheGameDoesNotKnow() {
            exists = false;

            assertEquals(Optional.of(Enums.FailureReason.BROKEN), buy(item(300, 0)));
            assertEquals(1_000, balance);
        }

        /** The requirement is the most useful reason to report. */
        @Test
        void executeRefusesALockedEntryBeforeTheLimitAndThePrice() {
            counts.put("e", 1);
            balance = 0;
            ShopEntryEntity locked =
                    entry(
                            "e",
                            5,
                            1,
                            List.of(),
                            List.of(new StatRequirementEntity("coins", 11)),
                            List.of());

            assertEquals(Optional.of(Enums.FailureReason.LOCKED), buy(locked));
        }

        /** A bought entry is not reported as too expensive. */
        @Test
        void executeRefusesAnEntryAtItsLimitBeforeThePrice() {
            counts.put("e", 1);
            balance = 0;

            assertEquals(Optional.of(Enums.FailureReason.LIMIT_REACHED), buy(item(5, 1)));
        }

        /** Nothing is taken and nothing is given. */
        @Test
        void executeLeavesAPlayerWhoCannotAffordItUncharged() {
            assertEquals(Optional.of(Enums.FailureReason.CANNOT_AFFORD), buy(item(1_001, 0)));
            assertEquals(1_000, balance);
            assertTrue(given.isEmpty());
        }

        /** Nobody pays for something they did not get. */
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

        /** The player must not be told they were not charged when the coins are gone. */
        @Test
        void executeReportsARefusedRefundAsItsOwnFailure() {
            failOn = "first";
            refunds = false;

            assertEquals(Optional.of(Enums.FailureReason.REFUND_FAILED), buy(commands("first")));
            assertEquals(700, balance);
            assertTrue(counts.isEmpty());
        }

        /** Some commands report success and change nothing. */
        @Test
        void executeRefundsCommandsThatDidNotTakeEffect() {
            ShopEntryEntity unverified =
                    entry(
                            "e",
                            300,
                            1,
                            List.of("first"),
                            List.of(),
                            List.of(new StatRequirementEntity("coins", 11)));

            assertEquals(Optional.of(Enums.FailureReason.VERIFY_FAILED), buy(unverified));
            assertEquals(1_000, balance);
            assertTrue(counts.isEmpty());
        }

        /** A price of 0 needs no coins. */
        @Test
        void executeGivesAFreeEntryWithNoBalance() {
            balance = 0;

            assertEquals(Optional.empty(), buy(item(0, 0)));
        }
    }
}
