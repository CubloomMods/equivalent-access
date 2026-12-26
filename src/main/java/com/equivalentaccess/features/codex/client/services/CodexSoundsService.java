package com.equivalentaccess.features.codex.client.services;

import com.equivalentaccess.features.codex.client.repositories.CodexSettingsRepository;
import com.equivalentaccess.features.codex.domain.calculators.SoundLevelCalculator;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

/**
 * The Codex's sounds, as loud as the player set them. A resource pack changes what they sound like
 * in {@code sounds.json}.
 */
public final class CodexSoundsService {
    /** The player's sound settings. */
    private final CodexSettingsRepository settings;

    /** Plays sounds as these settings allow. */
    public CodexSoundsService(CodexSettingsRepository settings) {
        this.settings = settings;
    }

    /** A sale was paid. */
    public void coins() {
        play("coins");
    }

    /** Another page of the Codex was opened. */
    public void page() {
        play("page");
    }

    /** A name without a namespace is one of the mod's own; a pack may name any other. */
    public void play(String name) {
        float level = SoundLevelCalculator.of(settings.sounds(), settings.soundVolume());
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
