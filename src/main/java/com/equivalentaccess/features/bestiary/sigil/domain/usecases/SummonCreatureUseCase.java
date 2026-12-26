package com.equivalentaccess.features.bestiary.sigil.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.bestiary.sigil.domain.gateways.SummonWorldGateway;
import com.equivalentaccess.features.bestiary.sigil.domain.repositories.SummonRulesRepository;
import java.util.Optional;

/** Summons a creature the pack allows. */
public final class SummonCreatureUseCase {
    /** What sigils may summon. */
    private final SummonRulesRepository rules;

    /** Allows what {@code rules} allows. */
    public SummonCreatureUseCase(SummonRulesRepository rules) {
        this.rules = rules;
    }

    /** Summons it, or says why not. */
    public Optional<Failure> execute(SummonCreatureParams params) {
        String id = params.entityId();
        SummonWorldGateway world = params.world();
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
