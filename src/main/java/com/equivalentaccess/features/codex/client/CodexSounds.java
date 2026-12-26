package com.equivalentaccess.features.codex.client;

import com.equivalentaccess.features.codex.domain.SoundLevel;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

/**
 * The Codex's sounds, as loud as the player set them. A resource pack changes what they sound like
 * in {@code sounds.json}.
 */
final class CodexSounds {
    /** The player's sound settings. */
    private final CodexSettings settings;

    /** Plays sounds as these settings allow. */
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

    /** A name without a namespace is one of the mod's own; a pack may name any other. */
    void play(String name) {
        float level = SoundLevel.of(settings.sounds(), settings.soundVolume());
        ResourceLocation id =
                name.contains(":") ? ResourceLocation.tryParse(name) : ModIdFormatter.id(name);
        if (level <= 0 || id == null) return;
        Minecraft.getInstance()
                .getSoundManager()
                .play(
                        SimpleSoundInstance.forUI(
                                SoundEvent.createVariableRangeEvent(id), 1f, level));
    }
}
