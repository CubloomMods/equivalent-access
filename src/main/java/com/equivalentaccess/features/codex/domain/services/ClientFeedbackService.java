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

    /** Whether coins may fly; no until the client says. */
    private BooleanSupplier flyingCoins = () -> false;

    /** Plays through {@code sounds}, and shows notices and flying coins while each allows. */
    public void use(Consumer<String> sounds, BooleanSupplier notices, BooleanSupplier flyingCoins) {
        this.sounds = sounds;
        this.notices = notices;
        this.flyingCoins = flyingCoins;
    }

    /** Plays a sound of the mod by its name in {@code sounds.json}, as loud as the player set. */
    public void play(String sound) {
        sounds.accept(sound);
    }

    /** Whether the player wants to see coins fly. */
    public boolean flyingCoins() {
        return flyingCoins.getAsBoolean();
    }

    /** Whether the player wants notices. */
    public boolean notices() {
        return notices.getAsBoolean();
    }
}
