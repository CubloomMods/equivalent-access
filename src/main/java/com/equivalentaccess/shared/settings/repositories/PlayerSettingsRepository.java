package com.equivalentaccess.shared.settings.repositories;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums.PriceTooltips;
import net.neoforged.neoforge.common.ModConfigSpec;

/** The player's own looks and sounds, kept in the client config. */
public final class PlayerSettingsRepository {
    /** Whether the Codex makes sounds. */
    private final ModConfigSpec.BooleanValue sounds;

    /** How loud they are, in percent. */
    private final ModConfigSpec.IntValue volume;

    /** When items outside the Codex show prices. */
    private final ModConfigSpec.EnumValue<PriceTooltips> priceTooltips;

    /** Whether coins fly to the balance when money comes in. */
    private final ModConfigSpec.BooleanValue flyingCoins;

    /** Whether unlocks and rewards show a toast. */
    private final ModConfigSpec.BooleanValue notices;

    /** What the game reads and saves these from. */
    private final ModConfigSpec spec;

    /** Defines the settings and their defaults. */
    public PlayerSettingsRepository() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        sounds = builder.comment("Play the Codex's sounds").define("sounds", true);
        volume =
                builder.comment("How loud they are, in percent")
                        .defineInRange("soundVolume", Constants.Codex.DEFAULT_VOLUME, 0, 100);
        priceTooltips =
                builder.comment("When items outside the Codex show prices")
                        .defineEnum("priceTooltips", PriceTooltips.ALWAYS);
        flyingCoins =
                builder.comment("Coins fly to the balance when money comes in")
                        .define("flyingCoins", true);
        notices =
                builder.comment(
                                "Show a notice when a sigil unlocks, a milestone is reached or a holding fills")
                        .define("notices", true);
        spec = builder.build();
    }

    /** The settings, to be registered as the client config. */
    public ModConfigSpec spec() {
        return spec;
    }

    /** True when the Codex may make sounds. */
    public boolean sounds() {
        return sounds.get();
    }

    /** The volume in percent, 0 to 100. */
    public int soundVolume() {
        return volume.get();
    }

    /** True when the Bestiary may show its notices. */
    public boolean notices() {
        return notices.get();
    }

    /** True when coins may fly. */
    public boolean flyingCoins() {
        return flyingCoins.get();
    }

    /** When items show prices outside the Codex. */
    public PriceTooltips priceTooltips() {
        return priceTooltips.get();
    }
}
