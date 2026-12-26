package com.equivalentaccess.features.bestiary.sigil.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.bestiary.sigil.domain.SummonRules;
import com.equivalentaccess.features.bestiary.sigil.domain.SummonWorld;
import java.util.Optional;

/** Summons a creature the pack allows. */
public final class SummonCreatureUseCase {
    /** What sigils may summon. */
    private final SummonRules rules;

    /** Allows what {@code rules} allows. */
    public SummonCreatureUseCase(SummonRules rules) {
        this.rules = rules;
    }

    /** Summons it, or says why not. */
    public Optional<Failure> execute(SummonCreatureParams params) {
        String id = params.entityId();
        SummonWorld world = params.world();
        if (!rules.allows(id)) {
            return Failure.of(Enums.FailureReason.NOT_ALLOWED);
        }
        if (!world.knows(id)) return Failure.of(Enums.FailureReason.NOT_FOUND);
        if (world.tooPeacefulFor(id)) return Failure.of(Enums.FailureReason.PEACEFUL);
        if (!world.hasRoom(id)) return Failure.of(Enums.FailureReason.NO_ROOM);
        if (!world.spawn(id)) return Failure.of(Enums.FailureReason.REFUSED);
        return Optional.empty();
    }
}
