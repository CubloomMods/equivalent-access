package com.equivalentaccess.features.shop.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.shop.domain.PurchaseFlow.CommandFailed;
import com.equivalentaccess.features.shop.domain.PurchaseFlow.Result;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PurchaseFlowTest {
    long balance;
    final List<String> ran = new ArrayList<>();
    int delivered;
    String failOn = null;

    final PurchaseFlow.Wallet wallet =
            new PurchaseFlow.Wallet() {
                @Override
                public boolean tryCharge(long emc) {
                    if (balance < emc) return false;
                    balance -= emc;
                    return true;
                }

                @Override
                public void refund(long emc) {
                    balance += emc;
                }
            };
    final PurchaseFlow.CommandRunner runner =
            command -> {
                if (command.equals(failOn)) throw new CommandFailed("boom");
                ran.add(command);
            };

    @BeforeEach
    void setUp() {
        balance = 1_000;
    }

    boolean verifies = true;

    Result buy(long price, int limit, int bought, String lock, List<String> commands) {
        return PurchaseFlow.buy(
                price,
                limit,
                bought,
                lock,
                commands,
                wallet,
                runner,
                () -> verifies,
                () -> delivered++);
    }

    @Test
    void anItemEntryChargesAndDelivers() {
        assertEquals(Result.BOUGHT, buy(300, 0, 0, "", List.of()));
        assertEquals(700, balance);
        assertEquals(1, delivered);
        assertTrue(ran.isEmpty());
    }

    @Test
    void aCommandEntryChargesAndRunsItsCommandsInOrderWithoutDelivering() {
        assertEquals(Result.BOUGHT, buy(300, 1, 0, "", List.of("first", "second")));
        assertEquals(700, balance);
        assertEquals(List.of("first", "second"), ran);
        assertEquals(0, delivered, "the stack of a command entry is only its icon");
    }

    @Test
    void aLockedEntryChangesNothing() {
        assertEquals(Result.LOCKED, buy(300, 0, 0, "Needs Water 25 (you have 3)", List.of("x")));
        assertEquals(1_000, balance);
        assertTrue(ran.isEmpty());
    }

    @Test
    void theLimitIsRespected() {
        assertEquals(Result.LIMIT_REACHED, buy(300, 1, 1, "", List.of("x")));
        assertEquals(Result.BOUGHT, buy(300, 2, 1, "", List.of("x")));
    }

    @Test
    void aPlayerWhoCannotAffordItIsNotChargedAndNothingRuns() {
        assertEquals(Result.CANNOT_AFFORD, buy(1_001, 0, 0, "", List.of("x")));
        assertEquals(1_000, balance);
        assertTrue(ran.isEmpty());
        assertEquals(0, delivered);
    }

    @Test
    void aFailingCommandRefundsTheChargeAndStopsTheRest() {
        failOn = "second";
        assertEquals(
                Result.COMMAND_FAILED, buy(300, 1, 0, "", List.of("first", "second", "third")));
        assertEquals(1_000, balance, "nobody pays for something they did not get");
        assertEquals(List.of("first"), ran, "commands after the failing one never run");
        assertEquals(0, delivered);
    }

    @Test
    void commandsThatDidNotTakeEffectRefundTheCharge() {
        verifies = false;
        assertEquals(Result.VERIFY_FAILED, buy(300, 1, 0, "", List.of("first")));
        assertEquals(1_000, balance, "nobody pays for something that did not happen");
        assertEquals(List.of("first"), ran);
        assertEquals(0, delivered);
    }

    @Test
    void verificationOnlyHappensAfterTheCommandsRan() {
        failOn = "first";
        verifies = false;
        assertEquals(Result.COMMAND_FAILED, buy(300, 1, 0, "", List.of("first")));
    }

    @Test
    void lockBeatsLimitBeatsPrice() {
        balance = 0;
        assertEquals(Result.LOCKED, buy(5, 1, 1, "locked", List.of()));
        assertEquals(Result.LIMIT_REACHED, buy(5, 1, 1, "", List.of()));
    }

    @Test
    void aFreeEntryNeedsNoBalance() {
        balance = 0;
        assertEquals(Result.BOUGHT, buy(0, 0, 0, "", List.of()));
    }
}
