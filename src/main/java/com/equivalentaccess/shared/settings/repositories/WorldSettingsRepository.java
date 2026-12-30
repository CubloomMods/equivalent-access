package com.equivalentaccess.shared.settings.repositories;

import com.equivalentaccess.core.constants.Constants;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * The settings of the world, kept in the server config: changed by the player in singleplayer and
 * by the owner of a server, and told to every client.
 */
public final class WorldSettingsRepository {
    /** Whether the Codex Table is craftable and opens the Codex. */
    private final ModConfigSpec.BooleanValue codexTable;

    /** The same for the Codex Tablet. */
    private final ModConfigSpec.BooleanValue codexTablet;

    /** Whether the key opens the Codex. */
    private final ModConfigSpec.BooleanValue codexKey;

    /** What a sale pays, in percent of the buy price. */
    private final ModConfigSpec.IntValue sellPercent;

    /** What holdings earn, in percent of the pack's numbers. */
    private final ModConfigSpec.IntValue generatorIncome;

    /** The same for what a sigil costs. */
    private final ModConfigSpec.IntValue sigilPrice;

    /** What the game reads and saves these from. */
    private final ModConfigSpec spec;

    /** Defines the settings and their defaults. */
    public WorldSettingsRepository() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        codexTable =
                builder.comment("The Codex Table can be crafted and used")
                        .define("codexTable", true);
        codexTablet =
                builder.comment("The Codex Tablet can be crafted and used")
                        .define("codexTablet", true);
        codexKey = builder.comment("The Codex key opens the Codex").define("codexKey", true);
        sellPercent =
                builder.comment("What selling pays, in percent of the buy price")
                        .defineInRange("sellPercent", Constants.Value.DEFAULT_SELL_PERCENT, 0, 100);
        generatorIncome = percent(builder, "generatorIncome", "What holdings earn, in percent");
        sigilPrice = percent(builder, "sigilPrice", "What sigils cost, in percent");
        spec = builder.build();
    }

    /** A percentage that changes nothing until set. */
    private static ModConfigSpec.IntValue percent(
            ModConfigSpec.Builder builder, String name, String comment) {
        return builder.comment(comment).defineInRange(name, 100, 0, Constants.Config.MOST_PERCENT);
    }

    /** The settings, to be registered as the server config. */
    public ModConfigSpec spec() {
        return spec;
    }

    /** True when the table is on. */
    public boolean codexTable() {
        return read(codexTable);
    }

    /** True when the tablet is on. */
    public boolean codexTablet() {
        return read(codexTablet);
    }

    /** True when the key is on. */
    public boolean codexKey() {
        return read(codexKey);
    }

    /** What a sale pays, in percent of the buy price. */
    public int sellPercent() {
        return read(sellPercent);
    }

    /** What holdings earn, in percent. */
    public int generatorIncome() {
        return read(generatorIncome);
    }

    /** What sigils cost, in percent. */
    public int sigilPrice() {
        return read(sigilPrice);
    }

    /** The value in use; the default while no world has loaded the settings. */
    private <T> T read(ModConfigSpec.ConfigValue<T> value) {
        return spec.isLoaded() ? value.get() : value.getDefault();
    }
}
