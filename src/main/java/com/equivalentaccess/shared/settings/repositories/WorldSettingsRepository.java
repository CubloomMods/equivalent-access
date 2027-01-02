package com.equivalentaccess.shared.settings.repositories;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.settings.registries.GameRuleCategoryRegistry;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * The settings of a world, held in its game rules. The common config gives each new world its
 * starting values.
 */
public final class WorldSettingsRepository {
    /** Whether the Codex Table is craftable and opens the Codex. */
    private final Setting<Boolean, GameRules.BooleanValue> codexTable;

    /** The same for the Codex Tablet. */
    private final Setting<Boolean, GameRules.BooleanValue> codexTablet;

    /** Whether the key opens the Codex. */
    private final Setting<Boolean, GameRules.BooleanValue> codexKey;

    /** What a sale pays, in percent of the buy price. */
    private final Setting<Integer, GameRules.IntegerValue> sellPercent;

    /** What stories earn, in percent of the pack's numbers. */
    private final Setting<Integer, GameRules.IntegerValue> generatorIncome;

    /** The same for what a sigil costs. */
    private final Setting<Integer, GameRules.IntegerValue> sigilPrice;

    /** What the game reads and saves the starting values from. */
    private final ModConfigSpec spec;

    /** Defines the starting values and their defaults. */
    public WorldSettingsRepository() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        codexTable = onOff(builder, "codexTable", "The Codex Table can be crafted and used");
        codexTablet = onOff(builder, "codexTablet", "The Codex Tablet can be crafted and used");
        codexKey = onOff(builder, "codexKey", "The Codex key opens the Codex");
        sellPercent =
                percent(
                        builder,
                        "sellPercent",
                        "What selling pays, in percent of the buy price",
                        Constants.Value.DEFAULT_SELL_PERCENT,
                        Constants.Config.MOST_SELL_PERCENT);
        generatorIncome =
                percent(
                        builder,
                        "generatorIncome",
                        "What stories earn, in percent",
                        Constants.Config.UNCHANGED_PERCENT,
                        Constants.Config.MOST_PERCENT);
        sigilPrice =
                percent(
                        builder,
                        "sigilPrice",
                        "What sigils cost, in percent",
                        Constants.Config.UNCHANGED_PERCENT,
                        Constants.Config.MOST_PERCENT);
        spec = builder.build();
    }

    /** The starting values, to be registered as the common config. */
    public ModConfigSpec spec() {
        return spec;
    }

    /**
     * Adds the game rules, each starting at the config's value; call once, on the game's thread and
     * after the common config has loaded.
     */
    public void registerRules() {
        codexTable.register(start(codexTable), GameRules.BooleanValue::create);
        codexTablet.register(start(codexTablet), GameRules.BooleanValue::create);
        codexKey.register(start(codexKey), GameRules.BooleanValue::create);
        sellPercent.register(
                start(sellPercent), n -> ranged(n, Constants.Config.MOST_SELL_PERCENT));
        generatorIncome.register(
                start(generatorIncome), n -> ranged(n, Constants.Config.MOST_PERCENT));
        sigilPrice.register(start(sigilPrice), n -> ranged(n, Constants.Config.MOST_PERCENT));
    }

    /** True when the table is on. */
    public boolean codexTable() {
        return onOff(codexTable);
    }

    /** True when the tablet is on. */
    public boolean codexTablet() {
        return onOff(codexTablet);
    }

    /** True when the key is on. */
    public boolean codexKey() {
        return onOff(codexKey);
    }

    /** What a sale pays, in percent of the buy price. */
    public int sellPercent() {
        return percent(sellPercent, Constants.Config.MOST_SELL_PERCENT);
    }

    /** What stories earn, in percent. */
    public int generatorIncome() {
        return percent(generatorIncome, Constants.Config.MOST_PERCENT);
    }

    /** What sigils cost, in percent. */
    public int sigilPrice() {
        return percent(sigilPrice, Constants.Config.MOST_PERCENT);
    }

    /** The config's value; its default while the config is not loaded. */
    private <T> T start(Setting<T, ?> setting) {
        return spec.isLoaded() ? setting.config.get() : setting.config.getDefault();
    }

    /** A switch that is on until a pack or a player says otherwise. */
    private static Setting<Boolean, GameRules.BooleanValue> onOff(
            ModConfigSpec.Builder builder, String name, String comment) {
        return new Setting<>(name, builder.comment(comment).gameRestart().define(name, true));
    }

    /** A percentage from 0 to {@code most}. */
    private static Setting<Integer, GameRules.IntegerValue> percent(
            ModConfigSpec.Builder builder, String name, String comment, int start, int most) {
        return new Setting<>(
                name, builder.comment(comment).gameRestart().defineInRange(name, start, 0, most));
    }

    /** A number rule that the command and the screen keep from 0 to {@code most}. */
    private static GameRules.Type<GameRules.IntegerValue> ranged(int start, int most) {
        return GameRules.IntegerValue.create(start, 0, most, (server, value) -> {});
    }

    /** The switch of the running world; the starting value while there is none. */
    private boolean onOff(Setting<Boolean, GameRules.BooleanValue> setting) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || setting.key.isEmpty()) return start(setting);
        return server.getGameRules().getBoolean(setting.key.get());
    }

    /** The percentage of the running world, kept in range whatever the world's file says. */
    private int percent(Setting<Integer, GameRules.IntegerValue> setting, int most) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || setting.key.isEmpty()) return start(setting);
        return Math.clamp(server.getGameRules().getInt(setting.key.get()), 0, most);
    }

    /** One setting: its starting value in the config and the game rule that holds it. */
    private static final class Setting<T, V extends GameRules.Value<V>> {
        /** The name of the rule and of the config entry. */
        private final String name;

        /** The starting value in the config. */
        private final ModConfigSpec.ConfigValue<T> config;

        /** The rule, once registered. */
        private Optional<GameRules.Key<V>> key = Optional.empty();

        /** A setting called {@code name} that starts at {@code config}. */
        Setting(String name, ModConfigSpec.ConfigValue<T> config) {
            this.name = name;
            this.config = config;
        }

        /** Adds the rule that {@code type} makes of {@code start}. */
        void register(T start, Function<T, GameRules.Type<V>> type) {
            key =
                    Optional.of(
                            GameRules.register(
                                    name, GameRuleCategoryRegistry.category(), type.apply(start)));
        }
    }
}
