package com.equivalentaccess.shared.settings.repositories;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.settings.entities.PercentRuleEntity;
import com.equivalentaccess.shared.settings.registries.WorldRulesRegistry;
import java.util.Map;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * The settings of a world, read from its game rules. The common config gives each new world its
 * starting values.
 */
public final class WorldSettingsRepository {
    /** Whether the Codex Table is craftable and opens the Codex. */
    private final ModConfigSpec.BooleanValue codexTable;

    /** The same for the Codex Tablet. */
    private final ModConfigSpec.BooleanValue codexTablet;

    /** Whether the key opens the Codex. */
    private final ModConfigSpec.BooleanValue codexKey;

    /** Whether the Estate feature is on. */
    private final ModConfigSpec.BooleanValue estateEnabled;

    /** Whether the Bestiary feature is on. */
    private final ModConfigSpec.BooleanValue bestiaryEnabled;

    /** Whether the Skills feature is on. */
    private final ModConfigSpec.BooleanValue skillsEnabled;

    /** Whether the Compasses feature is on. */
    private final ModConfigSpec.BooleanValue compassesEnabled;

    /** What a sale pays, in percent of the buy price. */
    private final ModConfigSpec.IntValue sellPercent;

    /** What stories earn, in percent of the pack's numbers. */
    private final ModConfigSpec.IntValue estateIncome;

    /** The same for what a sigil costs. */
    private final ModConfigSpec.IntValue sigilPrice;

    /** What the game reads and saves the starting values from. */
    private final ModConfigSpec spec;

    /** The rules of the running world. */
    private final WorldRulesRegistry rules;

    /** Defines the starting values; a running world's settings are read from {@code rules}. */
    public WorldSettingsRepository(WorldRulesRegistry rules) {
        this.rules = rules;
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        codexTable =
                onOff(
                        builder,
                        Constants.Rules.CODEX_TABLE,
                        "The Codex Table can be crafted and used");
        codexTablet =
                onOff(
                        builder,
                        Constants.Rules.CODEX_TABLET,
                        "The Codex Tablet can be crafted and used");
        codexKey = onOff(builder, Constants.Rules.CODEX_KEY, "The Codex key opens the Codex");
        estateEnabled =
                onOff(builder, Constants.Rules.ESTATE, "Estate stories pay and can be bought");
        bestiaryEnabled =
                onOff(
                        builder,
                        Constants.Rules.BESTIARY,
                        "The Bestiary page, its sigils and milestones");
        skillsEnabled = onOff(builder, Constants.Rules.SKILLS, "Skills can be seen and bought");
        compassesEnabled = onOff(builder, Constants.Rules.COMPASSES, "Compasses can be bought");
        sellPercent =
                percent(
                        builder,
                        Constants.Rules.SELL_PERCENT,
                        "What selling pays, in percent of the buy price",
                        Constants.Value.DEFAULT_SELL_PERCENT,
                        Constants.Config.MOST_SELL_PERCENT);
        estateIncome =
                percent(
                        builder,
                        Constants.Rules.ESTATE_INCOME,
                        "What stories earn, in percent",
                        Constants.Config.UNCHANGED_PERCENT,
                        Constants.Config.MOST_PERCENT);
        sigilPrice =
                percent(
                        builder,
                        Constants.Rules.SIGIL_PRICE,
                        "What sigils cost, in percent",
                        Constants.Config.UNCHANGED_PERCENT,
                        Constants.Config.MOST_PERCENT);
        spec = builder.build();
    }

    /** The starting values, to be registered as the common config. */
    public ModConfigSpec spec() {
        return spec;
    }

    /** What each on and off rule starts at, by its name. */
    public Map<String, Boolean> switchStarts() {
        return Map.of(
                Constants.Rules.CODEX_TABLE, start(codexTable),
                Constants.Rules.CODEX_TABLET, start(codexTablet),
                Constants.Rules.CODEX_KEY, start(codexKey),
                Constants.Rules.ESTATE, start(estateEnabled),
                Constants.Rules.BESTIARY, start(bestiaryEnabled),
                Constants.Rules.SKILLS, start(skillsEnabled),
                Constants.Rules.COMPASSES, start(compassesEnabled));
    }

    /** What each number rule starts at and may be, by its name. */
    public Map<String, PercentRuleEntity> percentStarts() {
        return Map.of(
                Constants.Rules.SELL_PERCENT,
                new PercentRuleEntity(start(sellPercent), Constants.Config.MOST_SELL_PERCENT),
                Constants.Rules.ESTATE_INCOME,
                new PercentRuleEntity(start(estateIncome), Constants.Config.MOST_PERCENT),
                Constants.Rules.SIGIL_PRICE,
                new PercentRuleEntity(start(sigilPrice), Constants.Config.MOST_PERCENT));
    }

    /** True when the table is on. */
    public boolean codexTable() {
        return onOff(Constants.Rules.CODEX_TABLE, codexTable);
    }

    /** True when the tablet is on. */
    public boolean codexTablet() {
        return onOff(Constants.Rules.CODEX_TABLET, codexTablet);
    }

    /** True when the key is on. */
    public boolean codexKey() {
        return onOff(Constants.Rules.CODEX_KEY, codexKey);
    }

    /** True when the Estate feature is on. */
    public boolean estateEnabled() {
        return onOff(Constants.Rules.ESTATE, estateEnabled);
    }

    /** True when the Bestiary feature is on. */
    public boolean bestiaryEnabled() {
        return onOff(Constants.Rules.BESTIARY, bestiaryEnabled);
    }

    /** True when the Skills feature is on. */
    public boolean skillsEnabled() {
        return onOff(Constants.Rules.SKILLS, skillsEnabled);
    }

    /** True when the Compasses feature is on. */
    public boolean compassesEnabled() {
        return onOff(Constants.Rules.COMPASSES, compassesEnabled);
    }

    /** What a sale pays, in percent of the buy price. */
    public int sellPercent() {
        return percent(
                Constants.Rules.SELL_PERCENT, sellPercent, Constants.Config.MOST_SELL_PERCENT);
    }

    /** What stories earn, in percent. */
    public int estateIncome() {
        return percent(Constants.Rules.ESTATE_INCOME, estateIncome, Constants.Config.MOST_PERCENT);
    }

    /** What sigils cost, in percent. */
    public int sigilPrice() {
        return percent(Constants.Rules.SIGIL_PRICE, sigilPrice, Constants.Config.MOST_PERCENT);
    }

    /** A switch that is on until a pack or a player says otherwise. */
    private static ModConfigSpec.BooleanValue onOff(
            ModConfigSpec.Builder builder, String name, String comment) {
        return builder.comment(comment).gameRestart().define(name, true);
    }

    /** A percentage from 0 to {@code most}. */
    private static ModConfigSpec.IntValue percent(
            ModConfigSpec.Builder builder, String name, String comment, int start, int most) {
        return builder.comment(comment).gameRestart().defineInRange(name, start, 0, most);
    }

    /** The config's value; its default while the config is not loaded. */
    private <T> T start(ModConfigSpec.ConfigValue<T> value) {
        return spec.isLoaded() ? value.get() : value.getDefault();
    }

    /** The switch of the running world; the starting value while there is none. */
    private boolean onOff(String name, ModConfigSpec.BooleanValue value) {
        return rules.onOff(name).orElseGet(() -> start(value));
    }

    /** The percentage of the running world, kept in range whatever the world's file says. */
    private int percent(String name, ModConfigSpec.IntValue value, int most) {
        return rules.percent(name)
                .map(set -> Math.clamp(set, 0, most))
                .orElseGet(() -> start(value));
    }
}
