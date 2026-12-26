package com.equivalentaccess.features.income.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import com.equivalentaccess.features.income.domain.Holdings;
import com.equivalentaccess.features.income.domain.IncomeRate;
import com.equivalentaccess.features.income.domain.IncomeSettings;
import com.equivalentaccess.features.income.domain.IncomeSettingsRepository;
import com.equivalentaccess.features.income.domain.StoredIncome;
import com.equivalentaccess.shared.economy.Wallet;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PayIncomeUseCase}. */
class PayIncomeUseCaseTest {
    /** The owner's copper. */
    private long balance = 1_000;

    /** A wallet over the balance. */
    private final Wallet wallet =
            new Wallet() {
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

    /** One generator that earns. */
    private final GeneratorRepository generators =
            () -> List.of(new Generator("g", "G", "i", 100, 60, 2));

    /** A payment every thirty seconds. */
    private final IncomeSettingsRepository settings = () -> new IncomeSettings(30, 20, 0);

    /** Pays by those settings. */
    private final PayIncomeUseCase pay =
            new PayIncomeUseCase(
                    settings,
                    new IncomeRate(generators, settings),
                    generators,
                    new Holdings(settings));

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
        void executePaysBaseAndGeneratorIncomeAndKeepsTheFraction() {
            estate.add("g");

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
            estate.add("g");
            Wallet closed =
                    new Wallet() {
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

        /** A capped generator's income waits to be collected. */
        @Test
        void executePaysOnlyTheBaseAndStartsACappedGeneratorsClock() {
            IncomeSettingsRepository capped = () -> new IncomeSettings(30, 20, 5);
            estate.add("g");

            new PayIncomeUseCase(
                            capped,
                            new IncomeRate(generators, capped),
                            generators,
                            new Holdings(capped))
                    .execute(new PayIncomeParams(20, estate, wallet, 700));

            assertEquals(600, estate.carry());
            assertEquals(new StoredIncome(0, 700), estate.stores.get("g"));
        }

        /** A cap set later must not pay the uncapped time again. */
        @Test
        void executeKeepsAnUncappedGeneratorsClockCurrent() {
            estate.add("g");
            estate.store("g", new StoredIncome(0, 5));

            tick(40);

            assertEquals(new StoredIncome(0, 40), estate.stores.get("g"));
        }

        /** Payouts follow the configured interval. */
        @Test
        void executeDoesNothingBetweenIntervals() {
            tick(19);

            assertEquals(0, estate.carry());
        }
    }
}
