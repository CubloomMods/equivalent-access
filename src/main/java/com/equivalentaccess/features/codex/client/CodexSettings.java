package com.equivalentaccess.features.codex.client;

import com.equivalentaccess.core.constants.CodexConstants;
import net.neoforged.neoforge.common.ModConfigSpec;

/** The player's own settings for the Codex, kept in the client config. */
final class CodexSettings {
    /** Whether the Codex makes sounds. */
    private final ModConfigSpec.BooleanValue sounds;

    /** How loud they are, in percent. */
    private final ModConfigSpec.IntValue volume;

    /** Whether items outside the Codex show prices. */
    private final ModConfigSpec.BooleanValue priceTooltips;

    /** Whether unlocks and milestones show a toast. */
    private final ModConfigSpec.BooleanValue notices;

    /** What the game reads and saves these from. */
    private final ModConfigSpec spec;

    /** Defines the settings and their defaults. */
    CodexSettings() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        sounds = builder.comment("Play the Codex's sounds").define("sounds", true);
        volume =
                builder.comment("How loud they are, in percent")
                        .defineInRange("soundVolume", CodexConstants.DEFAULT_VOLUME, 0, 100);
        priceTooltips =
                builder.comment("Show prices on items outside the Codex")
                        .define("priceTooltips", true);
        notices =
                builder.comment(
                                "Show a notice when a sigil unlocks, a milestone is reached or a holding fills")
                        .define("notices", true);
        spec = builder.build();
    }

    /** The settings, to be registered as the client config. */
    ModConfigSpec spec() {
        return spec;
    }

    /** True when the Codex may make sounds. */
    boolean sounds() {
        return sounds.get();
    }

    /** The volume in percent, 0 to 100. */
    int soundVolume() {
        return volume.get();
    }

    /** True when the Bestiary may show its notices. */
    boolean notices() {
        return notices.get();
    }

    /** True when items show prices outside the Codex. */
    boolean priceTooltips() {
        return priceTooltips.get();
    }
}
