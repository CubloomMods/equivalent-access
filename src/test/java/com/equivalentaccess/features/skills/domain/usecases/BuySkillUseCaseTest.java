package com.equivalentaccess.features.skills.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.CommandFailedException;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.codex.domain.entities.FixedPriceEntity;
import com.equivalentaccess.features.codex.domain.repositories.PurchaseRecordsRepository;
import com.equivalentaccess.features.economy.domain.entities.NoFacts;
import com.equivalentaccess.features.economy.domain.entities.StatRequirementEntity;
import com.equivalentaccess.features.economy.domain.gateways.WalletGateway;
import com.equivalentaccess.features.skills.domain.entities.RankEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolEntity;
import com.equivalentaccess.features.skills.domain.entities.SealEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillEntity;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link BuySkillUseCase}: one school of an open rank and a sealed one. */
class BuySkillUseCaseTest {
    /** The buyer's copper. */
    private long balance = 100;

    /** What was recorded, as "school/key". */
    private final Set<String> records = new HashSet<>();

    /** The commands run. */
    private final List<String> ran = new ArrayList<>();

    /** A skill that runs a command named after it. */
    private static SkillEntity skill(String id, long price) {
        return new SkillEntity(
                id,
                id,
                "{}",
                Optional.empty(),
                new FixedPriceEntity(price),
                List.of(),
                List.of(),
                List.of(id),
                List.of(),
                false,
                Optional.empty());
    }

    /** The school "s": rank 0 open, rank 1 behind a seal of 30. */
    private static final SchoolEntity SCHOOL =
            new SchoolEntity(
                    "s",
                    "S",
                    "{}",
                    0,
                    0,
                    Map.of(),
                    List.of(
                            new RankEntity(
                                    "one",
                                    "one",
                                    0,
                                    Optional.empty(),
                                    List.of(skill("a", 40), skill("bad", 10), skill("dear", 500))),
                            new RankEntity(
                                    "two",
                                    "two",
                                    0,
                                    Optional.of(
                                            new SealEntity(
                                                    new FixedPriceEntity(30),
                                                    List.of(),
                                                    List.of(),
                                                    List.of())),
                                    List.of(skill("b", 1)))));

    /** A school whose second seal has no commands and a check of this many coins. */
    private static SchoolEntity earned(long coins) {
        SealEntity seal =
                new SealEntity(
                        new FixedPriceEntity(30),
                        List.of(),
                        List.of(),
                        List.of(new StatRequirementEntity("coins", coins)));
        return new SchoolEntity(
                "s",
                "S",
                "{}",
                0,
                0,
                Map.of(),
                List.of(
                        new RankEntity("one", "one", 0, Optional.empty(), List.of()),
                        new RankEntity("two", "two", 0, Optional.of(seal), List.of())));
    }

    /** The school on sale. */
    private SchoolEntity school = SCHOOL;

    /** Buys the target and says why it was refused. */
    private Optional<Enums.FailureReason> buy(String target) {
        WalletGateway wallet =
                new WalletGateway() {
                    /** Takes from the balance when it is enough. */
                    @Override
                    public boolean tryCharge(long copper) {
                        if (balance < copper) return false;
                        balance -= copper;
                        return true;
                    }

                    /** Adds to the balance. */
                    @Override
                    public boolean add(long copper) {
                        balance += copper;
                        return true;
                    }
                };
        PurchaseRecordsRepository kept =
                new PurchaseRecordsRepository() {
                    /** 1 once recorded. */
                    @Override
                    public int bought(String school, String key) {
                        return records.contains(school + "/" + key) ? 1 : 0;
                    }

                    /** Records it. */
                    @Override
                    public void record(String school, String key) {
                        records.add(school + "/" + key);
                    }
                };
        return new BuySkillUseCase(() -> List.of(school))
                .execute(
                        new BuySkillParams(
                                "s",
                                target,
                                school -> new NoFacts(),
                                wallet,
                                kept,
                                command -> {
                                    if (command.equals("bad")) {
                                        throw new CommandFailedException("bad");
                                    }
                                    ran.add(command);
                                }))
                .failure()
                .map(Failure::reason);
    }

    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        @Test
        void executeSavesASealUnderItsRanksId() {
            assertEquals(Optional.empty(), buy("#1"));
            assertEquals(Set.of("skill:s/#two"), records);
        }

        @Test
        void executeRefusesAnEarnedSealThatIsAlreadyOpenWithoutCharging() {
            school = earned(10);
            assertEquals(Optional.of(Enums.FailureReason.LIMIT_REACHED), buy("#1"));
            assertEquals(100, balance);
        }

        @Test
        void executeNeverSellsASealThatHasACheckAndNoCommands() {
            school = earned(11);
            assertEquals(Optional.of(Enums.FailureReason.LOCKED), buy("#1"));
            assertEquals(100, balance);
            assertEquals(Set.of(), records);
        }

        @Test
        void executeSellsAnOpenSkillOnceAndRunsItsCommands() {
            assertEquals(Optional.empty(), buy("a"));
            assertEquals(Optional.of(Enums.FailureReason.LIMIT_REACHED), buy("a"));
            assertEquals(60, balance);
            assertEquals(List.of("a"), ran);
            assertTrue(records.contains("skill:s/a"));
        }

        @Test
        void executeChargesNothingForACommandThatFails() {
            assertEquals(Optional.of(Enums.FailureReason.COMMAND_FAILED), buy("bad"));
            assertEquals(100, balance);
            assertTrue(records.isEmpty());
        }

        @Test
        void executeRefusesWhatThePlayerCannotAfford() {
            assertEquals(Optional.of(Enums.FailureReason.CANNOT_AFFORD), buy("dear"));
        }

        @Test
        void executeSellsTheSkillsOfASealedRankOnlyAfterItsSeal() {
            assertEquals(Optional.of(Enums.FailureReason.LOCKED), buy("b"));
            assertEquals(Optional.empty(), buy("#1"));
            assertEquals(Optional.empty(), buy("b"));
            assertEquals(69, balance);
        }

        @Test
        void executeSellsNoSealForARankThatHasNone() {
            assertEquals(Optional.of(Enums.FailureReason.LIMIT_REACHED), buy("#0"));
            assertEquals(100, balance);
        }

        @Test
        void executeSellsNothingAlreadyBoughtEvenWithoutCoins() {
            records.add("skill:s/a");
            balance = 0;
            assertEquals(Optional.of(Enums.FailureReason.LIMIT_REACHED), buy("a"));
        }

        @Test
        void executeFindsNothingUnderAnUnknownTarget() {
            assertEquals(Optional.of(Enums.FailureReason.NOT_FOUND), buy("#5"));
        }
    }
}
