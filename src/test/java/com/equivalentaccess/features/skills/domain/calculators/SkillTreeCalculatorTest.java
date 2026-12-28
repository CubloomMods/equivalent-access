package com.equivalentaccess.features.skills.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.domain.entities.FixedPriceEntity;
import com.equivalentaccess.features.economy.domain.entities.NoFacts;
import com.equivalentaccess.features.economy.domain.entities.RequirementEntity;
import com.equivalentaccess.features.economy.domain.entities.StatRequirementEntity;
import com.equivalentaccess.features.skills.domain.entities.NeedEntity;
import com.equivalentaccess.features.skills.domain.entities.RankEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolStandingEntity;
import com.equivalentaccess.features.skills.domain.entities.SealEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillRequirementEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillStandingEntity;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SkillTreeCalculator}; {@link NoFacts} counts every statistic as 10. */
class SkillTreeCalculatorTest {
    /** A condition the player meets. */
    private static final List<RequirementEntity> MET =
            List.of(new StatRequirementEntity("coins", 10));

    /** A condition the player does not meet. */
    private static final List<RequirementEntity> UNMET =
            List.of(new StatRequirementEntity("coins", 11));

    /** Conditions with the usual icon. */
    private static List<SkillRequirementEntity> rules(List<RequirementEntity> conditions) {
        return conditions.stream().map(c -> new SkillRequirementEntity(c, "")).toList();
    }

    /** A skill with these conditions. */
    private static SkillEntity skill(
            String id,
            long price,
            List<SkillRequirementEntity> requires,
            List<String> after,
            List<RequirementEntity> verify) {
        return new SkillEntity(
                id,
                id,
                "{}",
                Optional.empty(),
                new FixedPriceEntity(price),
                requires,
                after,
                List.of(),
                verify,
                false,
                Optional.empty());
    }

    /** A skill that only costs coins. */
    private static SkillEntity plain(String id, long price) {
        return skill(id, price, List.of(), List.of(), List.of());
    }

    /** A seal with these conditions. */
    private static Optional<SealEntity> seal(
            long price, List<SkillRequirementEntity> requires, List<RequirementEntity> verify) {
        return Optional.of(
                new SealEntity(new FixedPriceEntity(price), requires, List.of(), verify));
    }

    /** The school of these ranks, as a player with these purchases and 100 coins stands. */
    private static SchoolStandingEntity stand(Set<String> bought, RankEntity... ranks) {
        SchoolEntity school = new SchoolEntity("s", "S", "{}", 0, 0, Map.of(), List.of(ranks));
        return SkillTreeCalculator.stand(
                school, new NoFacts(), (schoolId, key) -> bought.contains(key), 100);
    }

    /** A rank of these skills. */
    private static RankEntity rank(Optional<SealEntity> seal, SkillEntity... skills) {
        return new RankEntity("r", "r", 0, seal, List.of(skills));
    }

    /** The first skill of the first rank. */
    private static SkillStandingEntity first(SchoolStandingEntity school) {
        return school.ranks().get(0).skills().get(0);
    }

    @Nested
    @DisplayName("Method stand() behaves correctly")
    class Stand {
        @Test
        void standShowsTheProgressOfASealThatIsOnlyEarned() {
            SchoolStandingEntity school =
                    stand(Set.of(), rank(Optional.empty()), rank(seal(5, List.of(), UNMET)));
            assertFalse(school.ranks().get(1).buyable());
            assertEquals(0, school.ranks().get(1).price());
            assertEquals(10, school.ranks().get(1).needs().get(0).have());
            assertEquals(11, school.ranks().get(1).needs().get(0).need());
        }

        @Test
        void standKeepsASealThatIsOnlyEarnedClosedWhateverWasRecorded() {
            SchoolStandingEntity school =
                    stand(Set.of("#r"), rank(Optional.empty()), rank(seal(5, List.of(), UNMET)));
            assertFalse(school.ranks().get(1).open());
        }

        @Test
        void standSellsACheckedSealThatHasCommands() {
            Optional<SealEntity> sold =
                    Optional.of(
                            new SealEntity(
                                    new FixedPriceEntity(5), List.of(), List.of("c"), UNMET));
            SchoolStandingEntity school = stand(Set.of(), rank(Optional.empty()), rank(sold));
            assertTrue(school.ranks().get(1).buyable());
            assertEquals(5, school.ranks().get(1).price());
        }

        @Test
        void standKeepsABoughtSealOpenWhereverItsRankMoves() {
            RankEntity bought =
                    new RankEntity("kept", "r", 0, seal(5, List.of(), List.of()), List.of());
            SchoolStandingEntity moved =
                    stand(Set.of("#kept"), rank(Optional.empty()), rank(Optional.empty()), bought);
            assertTrue(moved.ranks().get(2).open());
            assertFalse(stand(Set.of("#0"), bought).ranks().get(0).open());
        }

        @Test
        void standOffersASkillOfAnOpenRankThePlayerCanPay() {
            SkillStandingEntity skill =
                    first(stand(Set.of(), rank(Optional.empty(), plain("a", 100))));
            assertEquals(Enums.SkillState.OPEN, skill.state());
            assertTrue(skill.buyable());
        }

        @Test
        void standDoesNotOfferWhatCostsMoreThanThePlayerHas() {
            SkillStandingEntity skill =
                    first(stand(Set.of(), rank(Optional.empty(), plain("a", 101))));
            assertEquals(Enums.SkillState.OPEN, skill.state());
            assertFalse(skill.buyable());
        }

        @Test
        void standLocksASkillWithAnUnmetCondition() {
            SkillStandingEntity skill =
                    first(
                            stand(
                                    Set.of(),
                                    rank(
                                            Optional.empty(),
                                            skill("a", 1, rules(UNMET), List.of(), List.of()))));
            assertEquals(Enums.SkillState.LOCKED, skill.state());
            assertEquals(List.of(new NeedEntity("coins", "", "", 10, 11, false)), skill.needs());
        }

        @Test
        void standCountsABoughtSkillAndOneLearnedElsewhereAsOwned() {
            SchoolStandingEntity school =
                    stand(
                            Set.of("a"),
                            rank(
                                    Optional.empty(),
                                    plain("a", 1),
                                    skill("b", 1, List.of(), List.of(), MET)));
            assertEquals(2, school.owned());
        }

        @Test
        void standLocksASkillUntilTheOneBeforeItIsOwned() {
            RankEntity rank =
                    rank(
                            Optional.empty(),
                            plain("a", 1),
                            skill("b", 1, List.of(), List.of("a"), List.of()));
            SkillStandingEntity before = stand(Set.of(), rank).ranks().get(0).skills().get(1);
            SkillStandingEntity after = stand(Set.of("a"), rank).ranks().get(0).skills().get(1);
            assertEquals(List.of(new NeedEntity("skill", "a", "{}", 0, 1, false)), before.needs());
            assertEquals(Enums.SkillState.LOCKED, before.state());
            assertEquals(Enums.SkillState.OPEN, after.state());
        }

        @Test
        void standKeepsASealedRankLockedUntilItsSealIsBought() {
            RankEntity rank = rank(seal(5, List.of(), List.of()), plain("a", 1));
            assertEquals(Enums.SkillState.LOCKED, first(stand(Set.of(), rank)).state());
            assertTrue(stand(Set.of(), rank).ranks().get(0).buyable());
            assertTrue(stand(Set.of("#r"), rank).ranks().get(0).open());
        }

        @Test
        void standOpensACheckedSealWhileItsCheckHoldsHoweverItCameTo() {
            SchoolStandingEntity school =
                    stand(Set.of(), rank(seal(5, List.of(), UNMET)), rank(seal(5, List.of(), MET)));
            assertFalse(school.ranks().get(0).open());
            assertTrue(school.ranks().get(1).open());
            assertEquals(0, school.reached());
        }

        @Test
        void standSellsASealOnlyWhileTheRankBelowIsOpen() {
            SchoolStandingEntity school =
                    stand(
                            Set.of(),
                            rank(seal(5, List.of(), List.of())),
                            rank(seal(5, List.of(), List.of())));
            assertTrue(school.ranks().get(0).buyable());
            assertFalse(school.ranks().get(1).buyable());
            assertFalse(school.ranks().get(1).hasSomethingToBuy());
        }

        @Test
        void standDoesNotSellASealWithAnUnmetCondition() {
            assertFalse(
                    stand(Set.of(), rank(seal(5, rules(UNMET), List.of())))
                            .ranks()
                            .get(0)
                            .buyable());
        }
    }
}
