package com.equivalentaccess.features.chronicle.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.chronicle.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.IncomeSettingsRepository;
import com.equivalentaccess.features.chronicle.domain.repositories.StoryRepository;
import com.equivalentaccess.features.chronicle.domain.services.IncomeRateService;
import com.equivalentaccess.features.chronicle.domain.services.StoryStoresService;
import com.equivalentaccess.features.economy.domain.gateways.WalletGateway;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PayIncomeUseCase}. */
class PayIncomeUseCaseTest {
    /** The owner's money. */
    private long balance = 1_000;

    /** A wallet over the balance. */
    private final WalletGateway wallet =
            new WalletGateway() {
                /** Takes from the balance when it is enough. */
                @Override
                public boolean tryCharge(long amount) {
                    if (balance < amount) return false;
                    balance -= amount;
                    return true;
                }

                /** Adds to what is kept. */
                @Override
                public boolean add(long amount) {
                    balance += amount;
                    return true;
                }
            };

    /** What the owner has. */
    private final FakeChronicle chronicle = new FakeChronicle();

    /** One story that earns. */
    private final StoryRepository stories =
            () -> List.of(new StoryEntity("g", "G", "i", 100, 60, 2));

    /** A base income of 30 and no cap. */
    private final IncomeSettingsRepository settings = () -> new IncomeSettingsEntity(30, 0);

    /** Pays by those settings. */
    private final PayIncomeUseCase pay =
            new PayIncomeUseCase(
                    new IncomeRateService(stories, settings),
                    stories,
                    new StoryStoresService(settings));

    /** Runs the payment for one server tick. */
    private void tick(int serverTick) {
        pay.execute(new PayIncomeParams(serverTick, chronicle, wallet, serverTick));
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** 90 per minute is 1.5 per second. */
        @Test
        void executePaysBaseAndStoryIncomeAndKeepsTheFraction() {
            chronicle.add("g", 1);

            tick(20);

            assertEquals(1_001, balance);
            assertEquals(1, chronicle.earned());
            assertEquals(600, chronicle.carry());
        }

        /** Rounding must lose nothing over time. */
        @Test
        void executePaysTheCarriedFractionWithTheNextPayout() {
            tick(20);
            tick(40);

            assertEquals(1_001, balance);
            assertEquals(0, chronicle.carry());
        }

        /** Lifetime earnings only count money that arrived. */
        @Test
        void executeCountsNothingAsEarnedWhenTheAccountRefuses() {
            chronicle.add("g", 1);
            WalletGateway closed =
                    new WalletGateway() {
                        /** Takes from the balance when it is enough. */
                        @Override
                        public boolean tryCharge(long amount) {
                            return false;
                        }

                        /** Adds to what is kept. */
                        @Override
                        public boolean add(long amount) {
                            return false;
                        }
                    };

            pay.execute(new PayIncomeParams(20, chronicle, closed, 20));

            assertEquals(0, chronicle.earned());
            assertEquals(600, chronicle.carry());
        }

        /** A capped story's income waits to be collected. */
        @Test
        void executePaysOnlyTheBaseAndStartsACappedStoriesClock() {
            IncomeSettingsRepository capped = () -> new IncomeSettingsEntity(30, 5);
            chronicle.add("g", 1);

            new PayIncomeUseCase(
                            new IncomeRateService(stories, capped),
                            stories,
                            new StoryStoresService(capped))
                    .execute(new PayIncomeParams(20, chronicle, wallet, 700));

            assertEquals(600, chronicle.carry());
            assertEquals(new StoredIncomeEntity(0, 700, 5), chronicle.stores.get("g"));
        }

        /** A cap set later must not pay the uncapped time again. */
        @Test
        void executeKeepsAnUncappedStoriesClockCurrent() {
            chronicle.add("g", 1);
            chronicle.store("g", new StoredIncomeEntity(0, 5, 0));

            tick(40);

            assertEquals(new StoredIncomeEntity(0, 40, 0), chronicle.stores.get("g"));
        }

        /** 60 a minute for the minute before the cap was removed. */
        @Test
        void executePaysOutWhatARemovedCapHadStored() {
            chronicle.add("g", 1);
            chronicle.store("g", new StoredIncomeEntity(0, 0, 5));

            tick(1_200);

            assertEquals(1_061, balance);
            assertEquals(61, chronicle.earned());
            assertEquals(new StoredIncomeEntity(0, 1_200, 0), chronicle.stores.get("g"));
        }

        /** The old cap still limits what is paid out, and nothing is paid twice. */
        @Test
        void executePaysOutARemovedCapOnlyOnce() {
            chronicle.add("g", 1);
            chronicle.store("g", new StoredIncomeEntity(0, 0, 2));

            tick(12_000);
            long paid = balance;
            tick(12_020);

            assertEquals(1_000 + 120 + 1, paid);
            assertEquals(paid + 2, balance);
        }

        /** A half under a removed cap is paid with the straight income. */
        @Test
        void executeMovesTheFractionOfARemovedCapIntoTheCarry() {
            chronicle.add("g", 1);
            chronicle.store("g", new StoredIncomeEntity(600, 20, 5));

            tick(20);

            assertEquals(1_002, balance);
            assertEquals(2, chronicle.earned());
            assertEquals(0, chronicle.carry());
            assertEquals(new StoredIncomeEntity(0, 20, 0), chronicle.stores.get("g"));
        }

        /** The whole amount is paid at once and the rest of it through the carry. */
        @Test
        void executePaysTheWholeAndCarriesTheRest() {
            chronicle.add("g", 1);
            chronicle.store("g", new StoredIncomeEntity(1_500, 20, 5));

            tick(20);
            tick(40);

            // 1 stored, then 90 a minute for two seconds on top of the 300 carried
            assertEquals(1_004, balance);
            assertEquals(300, chronicle.carry());
            assertEquals(new StoredIncomeEntity(0, 40, 0), chronicle.stores.get("g"));
        }

        /** A refused payment leaves the coins stored for the next try. */
        @Test
        void executeKeepsAPayOutTheAccountRefuses() {
            chronicle.add("g", 1);
            chronicle.store("g", new StoredIncomeEntity(0, 0, 5));
            WalletGateway closed =
                    new WalletGateway() {
                        /** Nothing is charged here. */
                        @Override
                        public boolean tryCharge(long amount) {
                            return false;
                        }

                        /** Takes nothing. */
                        @Override
                        public boolean add(long amount) {
                            return false;
                        }
                    };

            pay.execute(new PayIncomeParams(1_200, chronicle, closed, 1_200));

            assertEquals(60, chronicle.stores.get("g").amount());
            assertEquals(0, chronicle.earned());

            tick(1_220);

            assertEquals(0, chronicle.stores.get("g").amount());
        }

        /** The cap recorded is the one that applies should it be removed. */
        @Test
        void executeRecordsAChangedCap() {
            IncomeSettingsRepository capped = () -> new IncomeSettingsEntity(30, 5);
            chronicle.add("g", 1);
            chronicle.store("g", new StoredIncomeEntity(0, 700, 2));

            new PayIncomeUseCase(
                            new IncomeRateService(stories, capped),
                            stories,
                            new StoryStoresService(capped))
                    .execute(new PayIncomeParams(20, chronicle, wallet, 700));

            assertEquals(new StoredIncomeEntity(0, 700, 5), chronicle.stores.get("g"));
        }

        /** A pack's huge base income pays a large sum instead of wrapping around. */
        @Test
        void executeStaysPositiveForAHugeRate() {
            IncomeSettingsRepository huge = () -> new IncomeSettingsEntity(Long.MAX_VALUE, 0);
            balance = 0;

            new PayIncomeUseCase(
                            new IncomeRateService(stories, huge),
                            stories,
                            new StoryStoresService(huge))
                    .execute(new PayIncomeParams(20, chronicle, wallet, 20));

            assertTrue(balance > 0);
            assertTrue(chronicle.carry() >= 0);
        }

        /** An uncapped story never stored is left without a clock. */
        @Test
        void executeStartsNoClockForAnUncappedStory() {
            chronicle.add("g", 1);

            tick(20);

            assertTrue(chronicle.stores.isEmpty());
        }

        /** Payouts follow the configured interval. */
        @Test
        void executeDoesNothingBetweenIntervals() {
            tick(19);

            assertEquals(0, chronicle.carry());
        }
    }
}
