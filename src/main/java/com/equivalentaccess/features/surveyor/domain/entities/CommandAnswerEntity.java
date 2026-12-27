package com.equivalentaccess.features.surveyor.domain.entities;

import java.util.Optional;

/** Whether a finding command succeeded, and what its storage holds afterwards. */
public record CommandAnswerEntity(
        boolean succeeded,
        boolean pending,
        Optional<Boolean> found,
        Optional<Integer> x,
        Optional<Integer> z,
        Optional<String> dimension) {
    /** The answer of a command that did not run. */
    public static final CommandAnswerEntity FAILED =
            new CommandAnswerEntity(
                    false,
                    false,
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty());
}
