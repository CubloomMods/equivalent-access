package com.equivalentaccess.features.surveyor.domain.calculators;

import com.equivalentaccess.features.surveyor.domain.entities.CommandAnswerEntity;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import java.util.Optional;

/** Works out the spot a finding command answered with. */
public final class CommandAnswerCalculator {
    /** No instances: only static members. */
    private CommandAnswerCalculator() {}

    /**
     * The spot, for a player in {@code here}. A failed command may leave an older answer behind, so
     * it is not read.
     */
    public static Optional<FoundSpotEntity> spot(CommandAnswerEntity answer, String here) {
        if (!answer.succeeded() || !answer.found().orElse(true)) return Optional.empty();
        if (answer.x().isEmpty() || answer.z().isEmpty()) return Optional.empty();
        if (!answer.dimension().map(here::equals).orElse(true)) return Optional.empty();
        return Optional.of(new FoundSpotEntity(here, answer.x().get(), answer.z().get()));
    }
}
