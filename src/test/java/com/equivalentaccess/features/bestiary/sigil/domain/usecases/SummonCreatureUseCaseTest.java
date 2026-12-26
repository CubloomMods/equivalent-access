package com.equivalentaccess.features.bestiary.sigil.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.bestiary.sigil.domain.entities.LootRuleEntity;
import com.equivalentaccess.features.bestiary.sigil.domain.gateways.SummonWorldGateway;
import com.equivalentaccess.features.bestiary.sigil.domain.repositories.SummonRulesRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SummonCreatureUseCase}. */
class SummonCreatureUseCaseTest {
    /** Whether the game knows the creature. */
    private boolean known = true;

    /** Whether the difficulty forbids it. */
    private boolean peaceful;

    /** Whether spawning works. */
    private boolean spawns = true;

    /** Whether there is space. */
    private boolean room = true;

    /** The creatures spawned. */
    private final List<String> spawned = new ArrayList<>();

    /** A world that answers as the test set it. */
    private final SummonWorldGateway world =
            new SummonWorldGateway() {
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

    /** Uses a sigil of this creature and says why it failed. */
    private Optional<Enums.FailureReason> summon(String id) {
        SummonRulesRepository rules =
                new SummonRulesRepository() {
                    /** Only the one creature. */
                    @Override
                    public boolean allows(String entityId) {
                        return entityId.equals("m:a");
                    }

                    /** Not asked for when summoning. */
                    @Override
                    public LootRuleEntity loot(String entityId) {
                        return new LootRuleEntity(Enums.LootMode.FULL, Map.of());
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
