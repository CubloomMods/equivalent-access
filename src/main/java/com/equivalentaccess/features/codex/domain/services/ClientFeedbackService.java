package com.equivalentaccess.features.codex.domain.services;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * The player's sounds and notices, for features outside the Codex's own code. The window fills it
 * in on a client; on a server it stays silent.
 */
public final class ClientFeedbackService {
    /** Plays a sound by name; silent until the client provides it. */
    private Consumer<String> sounds = name -> {};

    /** Whether notices are wanted; no until the client says. */
    private BooleanSupplier notices = () -> false;

    /** Plays through {@code sounds} and shows notices while {@code notices} allows. */
    public void use(Consumer<String> sounds, BooleanSupplier notices) {
        this.sounds = sounds;
        this.notices = notices;
    }

    /** Plays a sound of the mod by its name in {@code sounds.json}, as loud as the player set. */
    public void play(String sound) {
        sounds.accept(sound);
    }

    /** Whether the player wants notices. */
    public boolean notices() {
        return notices.getAsBoolean();
    }
}
