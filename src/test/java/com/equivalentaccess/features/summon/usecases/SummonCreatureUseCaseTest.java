package com.equivalentaccess.features.summon.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.summon.domain.SummonSettings;
import com.equivalentaccess.features.summon.domain.SummonWorld;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SummonCreatureUseCaseTest {
    private boolean known = true;
    private boolean peaceful;
    private boolean spawns = true;
    private final List<String> spawned = new ArrayList<>();

    private final SummonWorld world =
            new SummonWorld() {
                @Override
                public boolean knows(String entityId) {
                    return known;
                }

                @Override
                public boolean tooPeacefulFor(String entityId) {
                    return peaceful;
                }

                @Override
                public boolean spawn(String entityId) {
                    if (spawns) spawned.add(entityId);
                    return spawns;
                }
            };

    private Optional<Enums.FailureReason> summon(String id) {
        return new SummonCreatureUseCase(() -> new SummonSettings(Set.of("m:a"), false, List.of()))
                .execute(new SummonCreatureParams(id, world))
                .map(Failure::reason);
    }

    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        @Test
        void executeSpawnsAListedCreature() {
            assertEquals(Optional.empty(), summon("m:a"));
            assertEquals(List.of("m:a"), spawned);
        }

        @Test
        void executeRefusesAnUnlistedCreature() {
            assertEquals(Optional.of(Enums.FailureReason.NOT_ALLOWED), summon("m:b"));
        }

        @Test
        void executeReportsACreatureTheGameDoesNotHave() {
            known = false;

            assertEquals(Optional.of(Enums.FailureReason.NOT_FOUND), summon("m:a"));
        }

        @Test
        void executeRefusesAHostileCreatureInAPeacefulWorld() {
            peaceful = true;

            assertEquals(Optional.of(Enums.FailureReason.PEACEFUL), summon("m:a"));
            assertTrue(spawned.isEmpty());
        }

        @Test
        void executeReportsASpawnTheGameRefused() {
            spawns = false;

            assertEquals(Optional.of(Enums.FailureReason.REFUSED), summon("m:a"));
        }
    }
}
