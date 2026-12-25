package com.equivalentaccess.core.errors;

import com.equivalentaccess.core.constants.Enums;
import java.util.Optional;

/** An expected way for an operation to fail. */
public record Failure(Enums.FailureReason reason) {
    /** A failure for this reason. */
    public static Optional<Failure> of(Enums.FailureReason reason) {
        return Optional.of(new Failure(reason));
    }
}
