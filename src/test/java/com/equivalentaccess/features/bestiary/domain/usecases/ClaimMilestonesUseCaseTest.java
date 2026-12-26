package com.equivalentaccess.features.bestiary.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.bestiary.data.models.OverrideModel;
import com.equivalentaccess.features.bestiary.domain.entities.BestiaryRulesEntity;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureOverrideEntity;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureSettingsEntity;
import com.equivalentaccess.features.bestiary.domain.entities.MilestoneEntity;
import com.equivalentaccess.features.bestiary.domain.entities.ProgressEntity;
import com.equivalentaccess.features.bestiary.domain.repositories.ClaimedMilestonesRepository;
import com.equivalentaccess.features.economy.account.domain.gateways.WalletGateway;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ClaimMilestonesUseCase}. */
class ClaimMilestonesUseCaseTest {
    /** The rewards already claimed. */
    private final Set<String> had = new HashSet<>();

    /** The commands run. */
    private final List<String> ran = new ArrayList<>();

    /** The copper paid. */
    private long paid;

    /** Claims kept in the test's set. */
    private final ClaimedMilestonesRepository claimed =
            new ClaimedMilestonesRepository() {
                /** What was claimed before. */
                @Override
                public boolean claimed(String key) {
                    return had.contains(key);
                }

                /** Remembered for the next kill. */
                @Override
                public void claim(String key) {
                    had.add(key);
                }
            };

    /** A wallet that only counts payments. */
    private final WalletGateway wallet =
            new WalletGateway() {
                /** Rewards never charge. */
                @Override
                public boolean tryCharge(long copper) {
                    throw new AssertionError("a reward charges nothing");
                }

                /** Counts what was paid. */
                @Override
                public boolean add(long copper) {
                    paid += copper;
                    return true;
                }
            };

    /** Claims after so many kills and returns the milestones given. */
    private List<Integer> claim(int kills, boolean summoned) {
        CreatureSettingsEntity settings =
                BestiaryRulesEntity.DEFAULT.resolve(
                        "m:x",
                        false,
                        OverrideModel.fromJson(
                                        JsonParser.parseString(
                                                        "{\"milestones\": [{\"kills\": 4, \"name\": \"Far\", \"coins\": 30},"
                                                                + " {\"kills\": 2, \"name\": \"Near\", \"coins\": 10,"
                                                                + " \"commands\": [\"a {player}\","
                                                                + " \"b %creature%\"]}]}")
                                                .getAsJsonObject())
                                .override());
        return new ClaimMilestonesUseCase()
                        .execute(
                                new ClaimMilestonesParams(
                                        "m:x",
                                        "Alex",
                                        settings,
                                        new ProgressEntity(kills, 0),
                                        summoned,
                                        claimed,
                                        wallet,
                                        ran::add))
                        .stream()
                        .map(MilestoneEntity::kills)
                        .toList();
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Each reward is given once, with the names filled in. */
        @Test
        void executeGivesAReachedMilestoneOnce() {
            assertEquals(List.of(), claim(1, false));
            assertEquals(List.of(2), claim(2, false));
            assertEquals(List.of(), claim(3, false));

            assertEquals(Set.of("m:x#Near"), had);
            assertEquals(10, paid);
            assertEquals(List.of("a Alex", "b m:x"), ran);
        }

        /** A player already past several gets them together, lowest first. */
        @Test
        void executeCatchesUpOnEveryPassedMilestone() {
            assertEquals(List.of(2, 4), claim(9, false));
            assertEquals(40, paid);
        }

        /** A pack that moves a named milestone does not pay it again. */
        @Test
        void executeDoesNotPayAMovedMilestoneAgain() {
            had.add("m:x#Hunter");

            List<MilestoneEntity> given =
                    new ClaimMilestonesUseCase()
                            .execute(
                                    new ClaimMilestonesParams(
                                            "m:x",
                                            "Alex",
                                            BestiaryRulesEntity.DEFAULT.resolve(
                                                    "m:x", false, CreatureOverrideEntity.NOTHING),
                                            new ProgressEntity(60, 0),
                                            false,
                                            claimed,
                                            wallet,
                                            ran::add));

            assertEquals(List.of(), given);
        }

        /** A sigil cannot earn its own discount or reward. */
        @Test
        void executeGivesNothingForASummonedKill() {
            assertEquals(List.of(), claim(9, true));
            assertEquals(0, paid);
        }
    }
}
