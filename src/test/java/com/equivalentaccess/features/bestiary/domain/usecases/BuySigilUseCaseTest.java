package com.equivalentaccess.features.bestiary.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.bestiary.data.models.OverrideModel;
import com.equivalentaccess.features.bestiary.domain.entities.BestiaryRulesEntity;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureOverrideEntity;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureSettingsEntity;
import com.equivalentaccess.features.bestiary.domain.entities.ProgressEntity;
import com.equivalentaccess.features.economy.domain.gateways.WalletGateway;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link BuySigilUseCase}. */
class BuySigilUseCaseTest {
    /** The buyer's copper. */
    private long balance = 100;

    /** How many sigils each purchase handed over. */
    private final List<Integer> handed = new ArrayList<>();

    /** A wallet over the balance. */
    private final WalletGateway wallet =
            new WalletGateway() {
                /** Takes it when it is there. */
                @Override
                public boolean tryCharge(long copper) {
                    if (copper > balance) return false;
                    balance -= copper;
                    return true;
                }

                /** Not used by a purchase. */
                @Override
                public boolean add(long copper) {
                    throw new AssertionError("a purchase adds nothing");
                }
            };

    /** Buys after so many kills and says why it was refused. */
    private Optional<Enums.FailureReason> buy(String id, int kills, long price, int count) {
        CreatureSettingsEntity settings =
                BestiaryRulesEntity.DEFAULT.resolve(id, false, CreatureOverrideEntity.NOTHING);
        return new BuySigilUseCase()
                .execute(
                        new BuySigilParams(
                                settings,
                                new ProgressEntity(kills, 0),
                                price,
                                count,
                                wallet,
                                handed::add))
                .map(Failure::reason);
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** The charge is the price times the number handed over. */
        @Test
        void executeChargesForEverySigilWithTheCorrectParameters() {
            assertEquals(Optional.empty(), buy("m:x", 10, 6, 16));
            assertEquals(4, balance);
            assertEquals(List.of(16), handed);
        }

        /** A refusal the page has no words for would show a raw key. */
        @Test
        void executeRefusesOnlyForReasonsThePageCanName() throws IOException {
            String lang =
                    Files.readString(
                            Path.of("src/main/resources/assets/equivalent_access/lang/en_us.json"));

            for (var refusal :
                    List.of(buy("m:x", 9, 6, 1), buy("m:x", 10, 101, 1), buy("m:x", 10, 0, 1))) {
                String reason = refusal.orElseThrow().name().toLowerCase(Locale.ROOT);
                assertTrue(
                        lang.contains("screen.equivalent_access.bestiary.refused." + reason),
                        reason);
            }
        }

        /** A pack's milestone discount makes the whole purchase cheaper. */
        @Test
        void executeTakesTheMilestoneDiscountOffTheTotal() {
            CreatureSettingsEntity discounted =
                    BestiaryRulesEntity.DEFAULT.resolve(
                            "m:x",
                            false,
                            OverrideModel.fromJson(
                                            JsonParser.parseString(
                                                            "{\"milestones\": [{\"kills\": 50,"
                                                                    + " \"name\": \"Hunter\","
                                                                    + " \"discount\": 10}]}")
                                                    .getAsJsonObject())
                                    .override());

            var failure =
                    new BuySigilUseCase()
                            .execute(
                                    new BuySigilParams(
                                            discounted,
                                            new ProgressEntity(50, 0),
                                            6,
                                            16,
                                            wallet,
                                            handed::add));

            assertEquals(Optional.empty(), failure.map(Failure::reason));
            assertEquals(100 - 87, balance);
        }

        /** A creature the pack hides is not sold, even once unlocked. */
        @Test
        void executeRefusesAHiddenCreature() {
            CreatureSettingsEntity hidden =
                    BestiaryRulesEntity.DEFAULT.resolve(
                            "m:x",
                            false,
                            OverrideModel.fromJson(
                                            JsonParser.parseString("{\"shown\": false}")
                                                    .getAsJsonObject())
                                    .override());

            var failure =
                    new BuySigilUseCase()
                            .execute(
                                    new BuySigilParams(
                                            hidden,
                                            new ProgressEntity(10, 0),
                                            1,
                                            1,
                                            wallet,
                                            handed::add));

            assertEquals(
                    Optional.of(Enums.FailureReason.NOT_ALLOWED), failure.map(Failure::reason));
            assertEquals(100, balance);
        }

        /** Locked, poor, off and made-up counts change nothing. */
        @Test
        void executeRefusesAndChangesNothing() {
            assertEquals(Optional.of(Enums.FailureReason.LOCKED), buy("m:x", 9, 6, 1));
            assertEquals(Optional.of(Enums.FailureReason.CANNOT_AFFORD), buy("m:x", 10, 101, 1));
            assertEquals(Optional.of(Enums.FailureReason.NOT_ALLOWED), buy("m:x", 10, 0, 1));
            assertEquals(Optional.of(Enums.FailureReason.NOT_ALLOWED), buy("m:x", 10, 1, 1000));
            assertEquals(
                    Optional.of(Enums.FailureReason.NOT_ALLOWED),
                    buy("minecraft:ender_dragon", 10, 1, 1));
            assertEquals(100, balance);
            assertEquals(List.of(), handed);
        }
    }
}
