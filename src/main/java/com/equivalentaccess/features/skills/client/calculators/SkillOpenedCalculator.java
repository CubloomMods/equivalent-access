package com.equivalentaccess.features.skills.client.calculators;

import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/** Which rank of a school opened between two answers of the server. */
public final class SkillOpenedCalculator {
    /** Holds functions only: never made. */
    private SkillOpenedCalculator() {}

    /** The highest rank that was closed before and is open now. */
    public static OptionalInt opened(SchoolViewEntity before, SchoolViewEntity after) {
        return IntStream.range(0, Math.min(before.ranks().size(), after.ranks().size()))
                .filter(i -> !before.ranks().get(i).open() && after.ranks().get(i).open())
                .max();
    }
}
