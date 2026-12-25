package com.equivalentaccess.features.codex.client;

import com.equivalentaccess.features.codex.domain.SoundLevel;
import com.equivalentaccess.shared.platform.ModIds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;

/**
 * The Codex's sounds, as loud as the player set them. A resource pack changes what they sound like
 * in {@code sounds.json}.
 */
final class CodexSounds {
    private final CodexSettings settings;

    CodexSounds(CodexSettings settings) {
        this.settings = settings;
    }

    /** A sale was paid. */
    void coins() {
        play("coins");
    }

    /** Another page of the Codex was opened. */
    void page() {
        play("page");
    }

    private void play(String name) {
        float level = SoundLevel.of(settings.sounds(), settings.soundVolume());
        if (level <= 0) return;
        Minecraft.getInstance()
                .getSoundManager()
                .play(
                        SimpleSoundInstance.forUI(
                                SoundEvent.createVariableRangeEvent(ModIds.id(name)), 1f, level));
    }
}
