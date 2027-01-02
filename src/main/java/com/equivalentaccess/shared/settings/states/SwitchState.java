package com.equivalentaccess.shared.settings.states;

import java.util.Optional;
import java.util.function.BooleanSupplier;

/** Remembers how a switch last stood, to tell when players must hear of it again. */
public final class SwitchState {
    /** The switch. */
    private final BooleanSupplier on;

    /** How it stood at the last look, empty before the first. */
    private Optional<Boolean> seen = Optional.empty();

    /** Watches {@code on}. */
    public SwitchState(BooleanSupplier on) {
        this.on = on;
    }

    /** Looks at the switch; true when it moved since the last look, false at the first. */
    public boolean changed() {
        boolean now = on.getAsBoolean();
        boolean changed = seen.isPresent() && seen.get() != now;
        seen = Optional.of(now);
        return changed;
    }
}
