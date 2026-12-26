package com.equivalentaccess.features.bestiary.domain;

import com.equivalentaccess.core.constants.BestiaryConstants;
import com.equivalentaccess.core.constants.Enums;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The shared rules of {@code bestiary.json}, and how they combine with the built-in choices and a
 * creature's own file. A creature's file wins over its mod's rules, those over the shared rules,
 * and those over what is built in.
 *
 * @param enabled whether the Bestiary page exists
 * @param sigils whether sigils can be had at all, unless a mod or creature says otherwise
 * @param loot what summoned creatures leave behind, when the pack says
 * @param mods rules for every creature of one mod, by namespace
 */
public record BestiaryRules(
        boolean enabled,
        boolean sigils,
        int killsToUnlock,
        int bossKillsToUnlock,
        int profitPercent,
        long emptyPrice,
        long moddedBossMinimum,
        Optional<Enums.LootMode> loot,
        Map<String, CreatureOverride> mods) {
    /** The rules of a pack that says nothing. */
    public static final BestiaryRules DEFAULT =
            new BestiaryRules(
                    true,
                    true,
                    BestiaryConstants.KILLS,
                    BestiaryConstants.BOSS_KILLS,
                    BestiaryConstants.PROFIT_PERCENT,
                    BestiaryConstants.EMPTY_PRICE,
                    BestiaryConstants.MODDED_BOSS_MINIMUM,
                    Optional.empty(),
                    Map.of());

    /** Keeps its own copy of the mod rules. */
    public BestiaryRules {
        mods = Map.copyOf(mods);
    }

    /**
     * The settings of one creature.
     *
     * @param taggedBoss whether the game's data tags it as a boss
     * @param own what the creature's own file says
     */
    public CreatureSettings resolve(String entityId, boolean taggedBoss, CreatureOverride own) {
        int colon = entityId.indexOf(':');
        String mod = colon < 0 ? "" : entityId.substring(0, colon);
        CreatureOverride said = own.over(mods.getOrDefault(mod, CreatureOverride.NOTHING));
        CreatureOverride built = builtIn(entityId);
        CreatureOverride all = said.over(built);
        boolean boss = all.boss().orElse(taggedBoss);
        boolean sigil = said.sigil().orElseGet(() -> sigils && built.sigil().orElse(true));
        return new CreatureSettings(
                all.shown().orElse(true),
                sigil,
                all.price(),
                all.kills().orElse(boss ? bossKillsToUnlock : killsToUnlock),
                boss,
                said.loot().or(() -> loot).orElse(Enums.LootMode.FULL),
                all.portraitScale(),
                all.profitPercent().orElse(profitPercent),
                all.keep(),
                all.codeDrops().orElse(List.of()),
                all.trophy().filter(t -> !t.equals(BestiaryConstants.NO_TROPHY)));
    }

    /** What the mod itself says about a few vanilla creatures. */
    private static CreatureOverride builtIn(String entityId) {
        return switch (entityId) {
            case BestiaryConstants.ENDER_DRAGON ->
                    choice(Optional.of(false), Optional.empty(), List.of(), Optional.empty());
            case BestiaryConstants.WITHER ->
                    choice(
                            Optional.empty(),
                            Optional.empty(),
                            List.of(BestiaryConstants.NETHER_STAR),
                            Optional.empty());
            case BestiaryConstants.WARDEN ->
                    choice(
                            Optional.empty(),
                            Optional.of(true),
                            List.of(),
                            Optional.of(BestiaryConstants.WARDENS_HEART));
            case BestiaryConstants.ELDER_GUARDIAN ->
                    choice(
                            Optional.empty(),
                            Optional.of(true),
                            List.of(),
                            Optional.of(BestiaryConstants.ELDER_GUARDIAN_EYE));
            default -> CreatureOverride.NOTHING;
        };
    }

    private static CreatureOverride choice(
            Optional<Boolean> sigil,
            Optional<Boolean> boss,
            List<String> codeDrops,
            Optional<String> trophy) {
        return new CreatureOverride(
                Optional.empty(),
                sigil,
                Optional.empty(),
                Optional.empty(),
                boss,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Map.of(),
                codeDrops.isEmpty() ? Optional.empty() : Optional.of(codeDrops),
                trophy);
    }
}
