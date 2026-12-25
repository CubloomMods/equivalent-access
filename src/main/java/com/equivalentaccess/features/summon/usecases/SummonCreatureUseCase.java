package com.equivalentaccess.features.summon.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.summon.domain.SummonSettingsRepository;
import com.equivalentaccess.features.summon.domain.SummonWorld;
import java.util.Optional;

/** Summons a creature the pack allows. */
public final class SummonCreatureUseCase {
    private final SummonSettingsRepository settings;

    /** Allows what {@code settings} lists. */
    public SummonCreatureUseCase(SummonSettingsRepository settings) {
        this.settings = settings;
    }

    /** Summons it, or says why not. */
    public Optional<Failure> execute(SummonCreatureParams params) {
        String id = params.entityId();
        SummonWorld world = params.world();
        if (!settings.get().allowed().contains(id)) {
            return Failure.of(Enums.FailureReason.NOT_ALLOWED);
        }
        if (!world.knows(id)) return Failure.of(Enums.FailureReason.NOT_FOUND);
        if (world.tooPeacefulFor(id)) return Failure.of(Enums.FailureReason.PEACEFUL);
        if (!world.spawn(id)) return Failure.of(Enums.FailureReason.REFUSED);
        return Optional.empty();
    }
}
