package com.equivalentaccess.features.codex.client;

import com.equivalentaccess.core.constants.CodexConstants;
import com.equivalentaccess.features.codex.domain.SoundLevel;
import com.equivalentaccess.shared.platform.ModIds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * The Codex's sounds and the player's settings for them. A resource pack changes what they sound
 * like in {@code sounds.json}.
 */
final class CodexSounds {
    private final ModConfigSpec.BooleanValue enabled;
    private final ModConfigSpec.IntValue volume;
    private final ModConfigSpec spec;

    CodexSounds() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        enabled = builder.comment("Play the Codex's sounds").define("sounds", true);
        volume =
                builder.comment("How loud they are, in percent")
                        .defineInRange("soundVolume", CodexConstants.DEFAULT_VOLUME, 0, 100);
        spec = builder.build();
    }

    /** The settings, to be registered as the client config. */
    ModConfigSpec spec() {
        return spec;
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
        float level = SoundLevel.of(enabled.get(), volume.get());
        if (level <= 0) return;
        Minecraft.getInstance()
                .getSoundManager()
                .play(
                        SimpleSoundInstance.forUI(
                                SoundEvent.createVariableRangeEvent(ModIds.id(name)), 1f, level));
    }
}
