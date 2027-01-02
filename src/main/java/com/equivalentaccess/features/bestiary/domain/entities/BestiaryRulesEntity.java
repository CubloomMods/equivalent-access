package com.equivalentaccess.features.bestiary.domain.entities;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.domain.mappers.SettingNamesMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The shared rules of {@code bestiary/settings.json}, and how they combine with the built-in
 * choices and a creature's own file. A creature's file wins over its mod's rules, those over the
 * shared rules, and those over what is built in.
 *
 * @param sigils whether sigils can be had at all, unless a mod or creature says otherwise
 * @param loot what summoned creatures leave behind, when the pack says
 * @param notices whether players are told when a sigil unlocks or a milestone is reached
 * @param unseenDrops what a page gives away of a drop not yet seen
 * @param milestones what further kills of a creature earn
 * @param bossMilestones the same for a boss
 * @param countedChance the least chance for a drop to count towards a sigil's price
 * @param mods rules for every creature of one mod, by namespace
 */
public record BestiaryRulesEntity(
        boolean sigils,
        int killsToUnlock,
        int bossKillsToUnlock,
        int profitPercent,
        double countedChance,
        long emptyPrice,
        long moddedBossMinimum,
        Optional<Enums.LootMode> loot,
        boolean notices,
        Enums.UnseenDrops unseenDrops,
        List<MilestoneEntity> milestones,
        List<MilestoneEntity> bossMilestones,
        Map<String, CreatureOverrideEntity> mods) {
    /** The built-in kills, to tell whether a pack changed them. */
    private static final int DEFAULT_KILLS = Constants.Bestiary.KILLS;

    /** The same for a boss. */
    private static final int DEFAULT_BOSS_KILLS = Constants.Bestiary.BOSS_KILLS;

    /** The rules of a pack that says nothing. */
    public static final BestiaryRulesEntity DEFAULT =
            new BestiaryRulesEntity(
                    true,
                    Constants.Bestiary.KILLS,
                    Constants.Bestiary.BOSS_KILLS,
                    Constants.Bestiary.PROFIT_PERCENT,
                    Constants.Bestiary.COUNTED_CHANCE,
                    Constants.Bestiary.EMPTY_PRICE,
                    Constants.Bestiary.MODDED_BOSS_MINIMUM,
                    Optional.empty(),
                    true,
                    Enums.UnseenDrops.CHANCE,
                    List.of(prize(50, "Hunter", 5_000), prize(100, "Slayer", 10_000)),
                    List.of(prize(10, "Champion", 50_000)),
                    Map.of());

    /** A built-in milestone: a rank and money paid once, with the sigil's price left alone. */
    private static MilestoneEntity prize(int kills, String name, long coins) {
        return new MilestoneEntity(kills, name, 0, coins, List.of(), Optional.empty());
    }

    /** Keeps its own copy of the mod rules. */
    public BestiaryRulesEntity {
        mods = Map.copyOf(mods);
        milestones = List.copyOf(milestones);
        bossMilestones = List.copyOf(bossMilestones);
    }

    /**
     * The settings of one creature.
     *
     * @param taggedBoss whether the game's data tags it as a boss
     * @param own what the creature's own file says
     */
    public CreatureSettingsEntity resolve(
            String entityId, boolean taggedBoss, CreatureOverrideEntity own) {
        int colon = entityId.indexOf(':');
        String mod = colon < 0 ? "" : entityId.substring(0, colon);
        CreatureOverrideEntity said =
                own.over(mods.getOrDefault(mod, CreatureOverrideEntity.NOTHING));
        CreatureOverrideEntity built = builtIn(entityId);
        CreatureOverrideEntity all = said.over(built);
        boolean boss = all.boss().orElse(taggedBoss);
        boolean sigil = said.sigil().orElseGet(() -> sigils && built.sigil().orElse(true));
        return new CreatureSettingsEntity(
                all.shown().orElse(true),
                sigil,
                all.price(),
                all.pricePercent().orElse(Constants.Config.UNCHANGED_PERCENT),
                all.kills().orElse(boss ? bossKillsToUnlock : killsToUnlock),
                boss,
                said.loot().or(() -> loot).orElse(Enums.LootMode.FULL),
                all.portraitScale(),
                all.profitPercent().orElse(profitPercent),
                all.countedChance().orElse(countedChance),
                all.keep(),
                all.codeDrops().orElse(List.of()),
                all.trophy().filter(t -> !t.equals(Constants.Bestiary.NO_TROPHY)),
                said.milestones().orElse(boss ? bossMilestones : milestones));
    }

    /**
     * Which layer decided each setting of a creature, by the setting's name in a file, in the order
     * of {@link SettingNamesMapper}.
     */
    public Map<String, Enums.SettingSource> sources(String entityId, CreatureOverrideEntity own) {
        int colon = entityId.indexOf(':');
        String mod = colon < 0 ? "" : entityId.substring(0, colon);
        List<CreatureOverrideEntity> layers =
                List.of(
                        own,
                        mods.getOrDefault(mod, CreatureOverrideEntity.NOTHING),
                        shared(),
                        builtIn(entityId));
        Map<String, Enums.SettingSource> sources = new LinkedHashMap<>();
        SettingNamesMapper.ALL.forEach((name, said) -> {
            Enums.SettingSource source = Enums.SettingSource.AUTOMATIC;
            for (int i = layers.size() - 1; i >= 0; i--) {
                if (said.test(layers.get(i))) source = Enums.SettingSource.values()[i];
            }
            sources.put(name, source);
        });
        pricedBy(layers, sources);
        return sources;
    }

    /**
     * Credits the price and its percentage to the one layer that prices the sigil, as one replaces
     * the other.
     */
    private static void pricedBy(
            List<CreatureOverrideEntity> layers, Map<String, Enums.SettingSource> sources) {
        for (int i = 0; i < layers.size(); i++) {
            CreatureOverrideEntity layer = layers.get(i);
            if (layer.price().isEmpty() && layer.pricePercent().isEmpty()) continue;
            Enums.SettingSource here = Enums.SettingSource.values()[i];
            Enums.SettingSource worked = Enums.SettingSource.AUTOMATIC;
            sources.put("price", layer.price().isPresent() ? here : worked);
            sources.put("pricePercent", layer.pricePercent().isPresent() ? here : worked);
            return;
        }
    }

    /** What the shared rules say that differs from a pack that says nothing. */
    private CreatureOverrideEntity shared() {
        return new CreatureOverrideEntity(
                Optional.empty(),
                Optional.of(false).filter(off -> !sigils),
                Optional.empty(),
                Optional.empty(),
                Optional.of(killsToUnlock)
                        .filter(k -> k != DEFAULT_KILLS || bossKillsToUnlock != DEFAULT_BOSS_KILLS),
                Optional.empty(),
                loot,
                Optional.empty(),
                Optional.of(profitPercent).filter(p -> p != Constants.Bestiary.PROFIT_PERCENT),
                Optional.of(countedChance).filter(c -> c != Constants.Bestiary.COUNTED_CHANCE),
                Map.of(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());
    }

    /** What the mod itself says about a few vanilla creatures. */
    private static CreatureOverrideEntity builtIn(String entityId) {
        return switch (entityId) {
            case Constants.Bestiary.ENDER_DRAGON ->
                    choice(Optional.of(false), Optional.empty(), List.of(), Optional.empty());
            case Constants.Bestiary.WITHER ->
                    choice(
                            Optional.empty(),
                            Optional.empty(),
                            List.of(Constants.Bestiary.NETHER_STAR),
                            Optional.empty());
            case Constants.Bestiary.WARDEN ->
                    choice(
                            Optional.empty(),
                            Optional.of(true),
                            List.of(),
                            Optional.of(Constants.Bestiary.WARDENS_HEART));
            case Constants.Bestiary.ELDER_GUARDIAN ->
                    choice(
                            Optional.empty(),
                            Optional.of(true),
                            List.of(),
                            Optional.of(Constants.Bestiary.ELDER_GUARDIAN_EYE));
            default -> CreatureOverrideEntity.NOTHING;
        };
    }

    /** The built-in settings of one vanilla creature. */
    private static CreatureOverrideEntity choice(
            Optional<Boolean> sigil,
            Optional<Boolean> boss,
            List<String> codeDrops,
            Optional<String> trophy) {
        return new CreatureOverrideEntity(
                Optional.empty(),
                sigil,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                boss,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Map.of(),
                codeDrops.isEmpty() ? Optional.empty() : Optional.of(codeDrops),
                trophy,
                Optional.empty());
    }
}
