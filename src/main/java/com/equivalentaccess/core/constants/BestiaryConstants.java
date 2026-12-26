package com.equivalentaccess.core.constants;

/** Fixed values and built-in choices of the Bestiary. */
public final class BestiaryConstants {
    /** The file of the shared rules. */
    public static final String RULES_FILE = "bestiary.json";

    /** The folder of the creature files, one per creature under its mod's folder. */
    public static final String CREATURE_FOLDER = "bestiary";

    /** Kills that unlock a sigil. */
    public static final int KILLS = 10;

    /** Kills that unlock the sigil of a boss. */
    public static final int BOSS_KILLS = 3;

    /** What farming earns over the price of a sigil, in percent, without Looting. */
    public static final int PROFIT_PERCENT = 25;

    /** What a sigil costs when the creature drops nothing that can be sold, in copper. */
    public static final long EMPTY_PRICE = 20;

    /** The least a modded boss's sigil costs while nothing prices its drops, in copper. */
    public static final long MODDED_BOSS_MINIMUM = 10_000;

    /** The word that takes a trophy away. */
    public static final String NO_TROPHY = "none";

    /** Without a sigil unless a pack says so: it needs the End fight around it. */
    public static final String ENDER_DRAGON = "minecraft:ender_dragon";

    /** Drops its star from code, so the loot table does not say so. */
    public static final String WITHER = "minecraft:wither";

    /** The wither's drop that code gives. */
    public static final String NETHER_STAR = "minecraft:nether_star";

    /** A boss although nothing tags it as one. */
    public static final String WARDEN = "minecraft:warden";

    /** A boss although nothing tags it as one. */
    public static final String ELDER_GUARDIAN = "minecraft:elder_guardian";

    /** What the warden alone drops. */
    public static final String WARDENS_HEART = "equivalent_access:wardens_heart";

    /** What the elder guardian alone drops. */
    public static final String ELDER_GUARDIAN_EYE = "equivalent_access:elder_guardian_eye";

    /** What a new pack finds in {@code bestiary.json}: nothing changed. */
    public static final String SAMPLE_RULES =
            """
            {
                "enabled": true,
                "sigils": true,
                "killsToUnlock": 10,
                "bossKillsToUnlock": 3,
                "profitPercent": 25,
                "emptyPrice": 20,
                "moddedBossMinimum": 10000,
                "loot": "full",
                "notices": true,
                "unseenDrops": "chance",
                "milestones": [
                    { "kills": 50, "name": "Hunter", "discount": 10 },
                    { "kills": 100, "name": "Slayer", "discount": 20 }
                ],
                "bossMilestones": [
                    { "kills": 10, "name": "Champion", "discount": 10 }
                ],
                "mods": {}
            }
            """;

    /** The tab id of the Bestiary. */
    public static final String TAB = "bestiary";

    /** Where the tab stands: after the collection. */
    public static final int TAB_ORDER = 5;

    /** The file the mod writes every creature's current settings to. */
    public static final String REFERENCE_FILE = "reference.json";

    /** Lines of the contents page shown at once. */
    public static final int ROWS = 10;

    /** Client ticks before an unanswered request for the journal is sent again. */
    public static final int RETRY_TICKS = 20;

    /** Server ticks between two looks at whether rules or values changed under open journals. */
    public static final int CHANGE_CHECK_TICKS = 20;

    /** The price of a sigil whose creature's drops are not learned yet. */
    public static final long PRICE_PENDING = -1;

    /** How many different drops of one creature a player's book remembers. */
    public static final int DROPS_REMEMBERED = 32;

    /** How often a creature's loot is rolled to learn what it drops. */
    public static final int SURVEY_ROLLS = 2_000;

    /** The share of kills from which a drop counts as common. */
    public static final double COMMON_SHARE = 0.5;

    /** The share of kills from which a drop counts as uncommon. */
    public static final double UNCOMMON_SHARE = 0.1;

    /** How many sigils the second button buys. */
    public static final int MANY = 16;

    /** The namespace of the game's own creatures. */
    public static final String VANILLA = "minecraft";

    /** The least ticks between two answered requests of one player. */
    public static final int REQUEST_TICKS = 10;

    /** How many creatures' heads are kept ready. */
    public static final int HEADS_KEPT = 128;

    /** The sound of a purchase, by its name in {@code sounds.json}. */
    public static final String BUY_SOUND = "bestiary.buy";

    /** The sound of a refused purchase. */
    public static final String REFUSED_SOUND = "bestiary.refused";

    /** Client ticks the answer to a purchase stays on the page. */
    public static final int ANSWER_TICKS = 60;

    /** The sound of an unlocked sigil. */
    public static final String UNLOCK_SOUND = "bestiary.unlock";

    /** The sound of a milestone, unless the pack names another. */
    public static final String MILESTONE_SOUND = "bestiary.milestone";

    /** Holds constants only: never made. */
    private BestiaryConstants() {}
}
