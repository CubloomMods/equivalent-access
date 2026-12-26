package com.equivalentaccess.features.summon.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.summon.domain.LootRule;
import com.equivalentaccess.features.summon.domain.SummonRules;
import com.equivalentaccess.features.summon.domain.SummonWorld;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SummonCreatureUseCase}. */
class SummonCreatureUseCaseTest {
    private boolean known = true;
    private boolean peaceful;
    private boolean spawns = true;
    private boolean room = true;
    private final List<String> spawned = new ArrayList<>();

    private final SummonWorld world =
            new SummonWorld() {
                /** As the test sets it. */
                @Override
                public boolean knows(String entityId) {
                    return known;
                }

                /** As the test sets it. */
                @Override
                public boolean tooPeacefulFor(String entityId) {
                    return peaceful;
                }

                /** As the test sets it. */
                @Override
                public boolean hasRoom(String entityId) {
                    return room;
                }

                /** Records the creature when the test lets it appear. */
                @Override
                public boolean spawn(String entityId) {
                    if (spawns) spawned.add(entityId);
                    return spawns;
                }
            };

    private Optional<Enums.FailureReason> summon(String id) {
        SummonRules rules =
                new SummonRules() {
                    /** Only the one creature. */
                    @Override
                    public boolean allows(String entityId) {
                        return entityId.equals("m:a");
                    }

                    /** Not asked for when summoning. */
                    @Override
                    public LootRule loot(String entityId) {
                        return new LootRule(Enums.LootMode.FULL, Map.of(), Optional.empty());
                    }
                };
        return new SummonCreatureUseCase(rules)
                .execute(new SummonCreatureParams(id, world))
                .map(Failure::reason);
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** The allowed path reaches the world. */
        @Test
        void executeSpawnsAListedCreature() {
            assertEquals(Optional.empty(), summon("m:a"));
            assertEquals(List.of("m:a"), spawned);
        }

        /** The whitelist is what stops any id being summoned. */
        @Test
        void executeRefusesAnUnlistedCreature() {
            assertEquals(Optional.of(Enums.FailureReason.NOT_ALLOWED), summon("m:b"));
        }

        /** A listed id can belong to a mod that is not installed. */
        @Test
        void executeReportsACreatureTheGameDoesNotHave() {
            known = false;

            assertEquals(Optional.of(Enums.FailureReason.NOT_FOUND), summon("m:a"));
        }

        /** It would vanish at once and waste the sigil. */
        @Test
        void executeRefusesAHostileCreatureInAPeacefulWorld() {
            peaceful = true;

            assertEquals(Optional.of(Enums.FailureReason.PEACEFUL), summon("m:a"));
            assertTrue(spawned.isEmpty());
        }

        /** A large creature must not appear inside the walls. */
        @Test
        void executeRefusesASpotWithoutRoom() {
            room = false;

            assertEquals(Optional.of(Enums.FailureReason.NO_ROOM), summon("m:a"));
            assertTrue(spawned.isEmpty());
        }

        /** The sigil must be kept when nothing appears. */
        @Test
        void executeReportsASpawnTheGameRefused() {
            spawns = false;

            assertEquals(Optional.of(Enums.FailureReason.REFUSED), summon("m:a"));
        }
    }
}
