package com.equivalentaccess.features.estate.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.economy.account.domain.gateways.WalletGateway;
import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.estate.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.estate.domain.repositories.HoldingRepository;
import com.equivalentaccess.features.estate.domain.repositories.IncomeSettingsRepository;
import com.equivalentaccess.features.estate.domain.services.HoldingStoresService;
import com.equivalentaccess.features.estate.domain.services.IncomeRateService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PayIncomeUseCase}. */
class PayIncomeUseCaseTest {
    /** The owner's copper. */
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

    /** What the owner has. */
    private final FakeEstate estate = new FakeEstate();

    /** One holding that earns. */
    private final HoldingRepository holdings =
            () -> List.of(new HoldingEntity("g", "G", "i", 100, 60, 2));

    /** A base income of 30 and no cap. */
    private final IncomeSettingsRepository settings = () -> new IncomeSettingsEntity(30, 0);

    /** Pays by those settings. */
    private final PayIncomeUseCase pay =
            new PayIncomeUseCase(
                    new IncomeRateService(holdings, settings),
                    holdings,
                    new HoldingStoresService(settings));

    /** Runs the payment for one server tick. */
    private void tick(int serverTick) {
        pay.execute(new PayIncomeParams(serverTick, estate, wallet, serverTick));
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** 90 per minute is 1.5 per second. */
        @Test
        void executePaysBaseAndHoldingIncomeAndKeepsTheFraction() {
            estate.add("g", 1);

            tick(20);

            assertEquals(1_001, balance);
            assertEquals(1, estate.earned());
            assertEquals(600, estate.carry());
        }

        /** Rounding must lose nothing over time. */
        @Test
        void executePaysTheCarriedFractionWithTheNextPayout() {
            tick(20);
            tick(40);

            assertEquals(1_001, balance);
            assertEquals(0, estate.carry());
        }

        /** Lifetime earnings only count copper that arrived. */
        @Test
        void executeCountsNothingAsEarnedWhenTheAccountRefuses() {
            estate.add("g", 1);
            WalletGateway closed =
                    new WalletGateway() {
                        /** Takes from the balance when it is enough. */
                        @Override
                        public boolean tryCharge(long copper) {
                            return false;
                        }

                        /** Adds to what is kept. */
                        @Override
                        public boolean add(long copper) {
                            return false;
                        }
                    };

            pay.execute(new PayIncomeParams(20, estate, closed, 20));

            assertEquals(0, estate.earned());
            assertEquals(600, estate.carry());
        }

        /** A capped holding's income waits to be collected. */
        @Test
        void executePaysOnlyTheBaseAndStartsACappedHoldingsClock() {
            IncomeSettingsRepository capped = () -> new IncomeSettingsEntity(30, 5);
            estate.add("g", 1);

            new PayIncomeUseCase(
                            new IncomeRateService(holdings, capped),
                            holdings,
                            new HoldingStoresService(capped))
                    .execute(new PayIncomeParams(20, estate, wallet, 700));

            assertEquals(600, estate.carry());
            assertEquals(new StoredIncomeEntity(0, 700), estate.stores.get("g"));
        }

        /** A cap set later must not pay the uncapped time again. */
        @Test
        void executeKeepsAnUncappedHoldingsClockCurrent() {
            estate.add("g", 1);
            estate.store("g", new StoredIncomeEntity(0, 5));

            tick(40);

            assertEquals(new StoredIncomeEntity(0, 40), estate.stores.get("g"));
        }

        /** A pack's huge base income pays a large sum instead of wrapping around. */
        @Test
        void executeStaysPositiveForAHugeRate() {
            IncomeSettingsRepository huge = () -> new IncomeSettingsEntity(Long.MAX_VALUE, 0);
            balance = 0;

            new PayIncomeUseCase(
                            new IncomeRateService(holdings, huge),
                            holdings,
                            new HoldingStoresService(huge))
                    .execute(new PayIncomeParams(20, estate, wallet, 20));

            assertTrue(balance > 0);
            assertTrue(estate.carry() >= 0);
        }

        /** An uncapped holding never stored is left without a clock. */
        @Test
        void executeStartsNoClockForAnUncappedHolding() {
            estate.add("g", 1);

            tick(20);

            assertTrue(estate.stores.isEmpty());
        }

        /** Payouts follow the configured interval. */
        @Test
        void executeDoesNothingBetweenIntervals() {
            tick(19);

            assertEquals(0, estate.carry());
        }
    }
}
