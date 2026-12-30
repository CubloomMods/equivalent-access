package com.equivalentaccess.core.constants;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Every named constant of the mod, one group for each area. */
public final class Constants {
    /** The mod's commands. */
    public static final class Command {
        /** The word every command starts with. */
        public static final String ROOT = "equivalentaccess";

        /** The permission level a command needs: an operator's. */
        public static final int PERMISSION = 2;

        /** Holds constants only: never made. */
        private Command() {}
    }

    /** Fixed values and built-in choices of the Bestiary. */
    public static final class Bestiary {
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

        /**
         * The least chance for one kill to give a drop for a sigil's price to count it: what a
         * buyer of ten sigils can expect to see.
         */
        public static final double COUNTED_CHANCE = 0.1;

        /** What a sigil costs when the creature drops nothing that can be sold. */
        public static final long EMPTY_PRICE = 200;

        /** The least a modded boss's sigil costs while nothing prices its drops. */
        public static final long MODDED_BOSS_MINIMUM = 100_000;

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
                    "countedChance": 0.1,
                    "emptyPrice": 200,
                    "moddedBossMinimum": 100000,
                    "loot": "full",
                    "notices": true,
                    "unseenDrops": "chance",
                    "milestones": [
                        { "kills": 50, "name": "Hunter", "coins": 5000 },
                        { "kills": 100, "name": "Slayer", "coins": 10000 }
                    ],
                    "bossMilestones": [
                        { "kills": 10, "name": "Champion", "coins": 50000 }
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
        public static final int ROWS = 5;

        /** Client ticks before an unanswered request for the journal is sent again. */
        public static final int RETRY_TICKS = 20;

        /**
         * Server ticks between two looks at whether rules or values changed under open journals.
         */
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
        private Bestiary() {}
    }

    /** Fixed values of the chat filter. */
    public static final class Chat {
        /** The file of the chat filters. */
        public static final String FILE = "chat_filters.json";

        /** The filter file a fresh install gets: nothing is hidden. */
        public static final String SAMPLE =
                """
                {
                  "hide": []
                }
                """;

        /** Holds constants only: never made. */
        private Chat() {}
    }

    /** Sizes and names of the Codex window. */
    public static final class Codex {
        /** Window width in pixels. */
        public static final int WIDTH = 180;

        /** Window height in pixels. */
        public static final int HEIGHT = 216;

        /** Height of the tab row, which is the open tab's. */
        public static final int TAB_HEIGHT = 22;

        /** Height of a closed tab, which sits lower than the open one. */
        public static final int CLOSED_TAB_HEIGHT = 18;

        /** The widest and the narrowest a closed tab gets while there is room. */
        public static final int CLOSED_TAB_WIDEST = 40, CLOSED_TAB_NARROWEST = 18;

        /** Between two tabs. */
        public static final int TAB_GAP = 1;

        /** In the open tab: the icon, the space after it, and both sides together. */
        public static final int TAB_ICON = 16, TAB_ICON_GAP = 3, TAB_PADDING = 10;

        /** The folders of the looks shipped as resource packs, besides the mod's own. */
        public static final java.util.List<String> STYLES =
                java.util.List.of("archive", "brass", "tech");

        /** The tab id of the collection, the first page. */
        public static final String COLLECTION_TAB = "collection";

        /** Width of one cell of the catalog grid. */
        public static final int CELL = 18;

        /** Columns of the catalog grid. */
        public static final int GRID_COLUMNS = 9;

        /** Rows of the catalog grid that are shown at once. */
        public static final int GRID_ROWS = 5;

        /** Left edge of the grid inside the window. */
        public static final int GRID_X = 9;

        /** Top edge of the grid inside the window. */
        public static final int GRID_Y = 39;

        /** Names listed in the question before a sale; the rest are counted. */
        public static final int LISTED_CONTENTS = 5;

        /** Slots of the player's inventory in the menu; they come first. */
        public static final int INVENTORY_SLOTS = 36;

        /** The menu's sell slot. */
        public static final int SELL_SLOT = INVENTORY_SLOTS;

        /** The key under the theme's {@code icons} for the item shown in the empty sell slot. */
        public static final String SELL_ICON = "sell";

        /** Stands for the cursor where a slot index is expected. */
        public static final int CURSOR = -1;

        /** Left edge of the inventory inside the window. */
        public static final int INVENTORY_X = 10;

        /** Top edge of the inventory inside the window. */
        public static final int INVENTORY_Y = 133;

        /** Left edge of the sell slot. */
        public static final int SELL_X = 154;

        /** Top edge of the sell slot. */
        public static final int SELL_Y = 19;

        /** Top of the line that says why a trade failed, inside the window. */
        public static final int NOTICE_Y = 110;

        /** Client ticks that line stays. */
        public static final int NOTICE_TICKS = 80;

        /** Left edge of the scrollbar inside the window. */
        public static final int SCROLL_X = 173;

        /** Width of the scrollbar. */
        public static final int SCROLL_WIDTH = 4;

        /** The thumb of the scrollbar is never shorter than this. */
        public static final int SMALLEST_THUMB = 8;

        /** How loud the Codex plays when the player has not chosen, in percent. */
        public static final int DEFAULT_VOLUME = 60;

        /** Top of the search box inside the window. */
        public static final int SEARCH_Y = 20;

        /** Width of the search box. */
        public static final int SEARCH_WIDTH = 141;

        /** Height of the search box. */
        public static final int SEARCH_HEIGHT = 14;

        /** How often the server looks whether prices changed, in ticks. */
        public static final int VALUE_CHECK_TICKS = 20;

        /** The file that turns the ways into the Codex on and off. */
        public static final String ACCESS_FILE = "access.json";

        /** What a new pack finds in {@code access.json}: every way on. */
        public static final String SAMPLE_ACCESS =
                """
                {
                    "table": true,
                    "tablet": true,
                    "key": true
                }
                """;

        /**
         * Blocks past normal reach that a player may step from the table before the Codex closes.
         */
        public static final double TABLE_EXTRA_REACH = 4.0;

        /** Stands for "no inventory slot is held in place". */
        public static final int NO_KEPT_SLOT = -1;

        /** Holds constants only: never made. */
        /** The sound of turning a page or changing what a list shows, in {@code sounds.json}. */
        public static final String PAGE_SOUND = "page";

        /** The sound of marking, locking or answering, in {@code sounds.json}. */
        public static final String CLICK_SOUND = "click";

        /** The sound of a click that cannot be carried out, in {@code sounds.json}. */
        public static final String REFUSED_SOUND = "refused";

        private Codex() {}
    }

    /** Fixed names of the conditions shops and rewards use. */
    public static final class Condition {
        /** The start of the statistic that counts how often a creature was defeated. */
        public static final String KILLED_PREFIX = "killed:";

        /** The statistic of every creature defeated. */
        public static final String KILLED_STAT = "killed";

        /**
         * The start of the statistic that counts how often a block, or a tag of blocks, was mined.
         */
        public static final String MINED_PREFIX = "mined:";

        /** The statistic of the blocks covered on foot. */
        public static final String WALKED_STAT = "walked";

        /** The centimetres the game counts in one block of walking. */
        public static final int CENTIMETRES_A_BLOCK = 100;

        /** The key of a player's saved data that holds every mod attachment. */
        public static final String ATTACHMENTS_KEY = "neoforge:attachments";

        /** How many words of a label the narrow line under an entry shows. */
        public static final int BRIEF_WORDS = 1;

        /** Holds constants only: never made. */
        private Condition() {}
    }

    /** Limits and defaults of the skill schools. */
    public static final class Skills {
        /** Server ticks before a player's next request for the schools is answered. */
        public static final int REQUEST_TICKS = 10;

        /** Server ticks between two purchases of a player that are answered. */
        public static final int ACTION_TICKS = 4;

        /** The stack drawn on a seal's card. */
        public static final String SEAL_ICON = "{\"id\":\"minecraft:writable_book\",\"count\":1}";

        /** The shade over the icon of a locked skill. */
        public static final int LOCKED_VEIL = 0x99140C08;

        /** How long the news of an opened rank stays. */
        public static final long BANNER_MILLIS = 2_500;

        /** The biggest a skill is drawn on a ring. */
        public static final int NODE = 22;

        /** Client ticks between two askings for the schools while the page is shown. */
        public static final int REFRESH_TICKS = 20;

        /** The results a search shows at once. */
        public static final int RESULTS = 6;

        /** The longest a search may be. */
        public static final int LONGEST_QUERY = 32;

        /** The id of the Skills tab. */
        public static final String TAB = "skills";

        /** Where the Skills tab stands, between the compasses and the shops. */
        public static final int TAB_ORDER = 20;

        /** The rank numbers on the tabs. */
        public static final java.util.List<String> NUMERALS =
                java.util.List.of("I", "II", "III", "IV", "V", "VI", "VII");

        /** The folder of school files. */
        public static final String FOLDER = "skills";

        /** The most schools the wheel holds. */
        public static final int MAX_SCHOOLS = 12;

        /** The most ranks the tabs hold. */
        public static final int MAX_RANKS = 7;

        /** The most skills one ring holds. */
        public static final int MAX_SKILLS = 13;

        /** The icon of a school or skill that names none. */
        public static final String DEFAULT_ICON = "minecraft:book";

        /** The colour of a school or rank that names none. */
        public static final int DEFAULT_COLOR = 0xFFC89838;

        /** The alpha of a colour written without one. */
        public static final int OPAQUE = 0xFF000000;

        /** The order of a school that names none. */
        public static final int DEFAULT_ORDER = 100;

        /** Holds constants only: never made. */
        private Skills() {}
    }

    /** How config files are watched. */
    public static final class Config {
        /** A config source is looked at no more often than this. */
        public static final long LOOK_MILLIS = 1_000;

        /** The most problems the check command writes out. */
        public static final int MOST_PROBLEMS_SHOWN = 20;

        /** Each example a new config folder gets, by file name. */
        public static final java.util.Map<String, String> EXAMPLES =
                java.util.Map.of(
                        Codex.ACCESS_FILE, Codex.SAMPLE_ACCESS,
                        Value.VALUES_FILE, Value.SAMPLE_VALUES,
                        Value.ECONOMY_FILE, Value.SAMPLE_ECONOMY,
                        Knowledge.FILE, Knowledge.SAMPLE,
                        Bestiary.RULES_FILE, Bestiary.SAMPLE_RULES,
                        Chat.FILE, Chat.SAMPLE,
                        Compass.FILE, Compass.SAMPLE);

        /** Where the longer examples lie inside the mod. */
        public static final String SHIPPED_EXAMPLES_ROOT = "/equivalent_access/examples/";

        /** The examples shipped as files, by their name in the config folder. */
        public static final java.util.List<String> SHIPPED_EXAMPLES =
                java.util.List.of(
                        "estate.json",
                        "rewards.json",
                        "skills/body.json",
                        "skills/blade.json",
                        "skills/craft.json",
                        "skills/road.json",
                        "skills/sea.json",
                        "skills/wild.json");

        /** Holds constants only: never made. */
        private Config() {}
    }

    /** Names, defaults and samples of the income feature. */
    public static final class Income {
        /** The file of the holdings. */
        public static final String FILE = "estate.json";

        /** The icon of a holding that names none. */
        public static final String DEFAULT_ICON = "minecraft:gold_ingot";

        /** No price or income goes past this, so that sums of them cannot wrap around. */
        public static final long MOST_AMOUNT = Long.MAX_VALUE / 4;

        /** How much more each further holding costs when the file does not say. */
        public static final double DEFAULT_COST_GROWTH = 1.15;

        /** Passive income is paid once a second. */
        public static final int TICKS_PER_PAYOUT = 20;

        /** How long a holding fills before it stops, unless the pack says otherwise. */
        public static final int DEFAULT_CAP_MINUTES = 120;

        /** How many the middle seal buys, unless the pack says otherwise. */
        public static final int DEFAULT_BULK = 10;

        /** The most one purchase buys, unless the pack says otherwise. */
        public static final int DEFAULT_MOST_PER_PURCHASE = 1_000;

        /** The most a pack may let one purchase buy, as every price is worked out. */
        public static final int LARGEST_PURCHASE = 10_000;

        /** The holdings named in the hover over "Collect all", unless the pack says otherwise. */
        public static final int DEFAULT_LISTED = 8;

        /** The most holdings that hover may name, so that it fits a screen. */
        public static final int LARGEST_LISTED = 20;

        /** Game ticks in a minute. */
        public static final long TICKS_PER_MINUTE = 20L * 60L;

        /** The tab id of the Estate. */
        public static final String ESTATE_TAB = "estate";

        /** Where the Estate tab goes in the tab row. */
        public static final int ESTATE_TAB_ORDER = 10;

        /** The height of one holding on the index, the gap under its card included. */
        public static final int ROW_HEIGHT = 25;

        /** The left edge of a holding's card on the index. */
        public static final int CARD_LEFT = 10;

        /** How wide that card is. */
        public static final int CARD_WIDTH = 160;

        /** Where a holding's name starts on its card. */
        public static final int NAME_LEFT = 35;

        /** Holding rows on one page. */
        public static final int ROWS_PER_PAGE = 5;

        /** Pixels from the top of the window to the first row. */
        public static final int FIRST_ROW_Y = 36;

        /** How long a purchase or collection is waited for; a refused one is forgotten after it. */
        public static final int ANSWER_TICKS = 40;

        /** The longest wait still told in minutes. */
        public static final long LONGEST_IN_MINUTES = 90;

        /** The longest wait still told in hours. */
        public static final long LONGEST_IN_HOURS = 48;

        /** The scene of a holding that names none, or one no resource pack has. */
        public static final String DEFAULT_SCENE = "equivalent_access:workshop";

        /** The numbers owned at which a scene grows, for a holding without tiers. */
        public static final List<Integer> SCENE_STEPS = List.of(10, 25, 50);

        /** A scene picture's width. */
        public static final int SCENE_WIDTH = 152;

        /** A scene picture's height. */
        public static final int SCENE_HEIGHT = 52;

        /** The sound of a seal coming down, in {@code sounds.json}. */
        public static final String STAMP_SOUND = "estate.stamp";

        /** The sound of collecting, in {@code sounds.json}. */
        public static final String COLLECT_SOUND = "coins";

        /** The sound of a holding filling up, in {@code sounds.json}. */
        public static final String FULL_SOUND = "estate.full";

        /** The fewest ticks between two answers to a client asking how its estate stands. */
        public static final int REQUEST_TICKS = 10;

        /** The fewest ticks between two purchases or collections answered for one player. */
        public static final int ACTION_TICKS = 4;

        /** The sound of signing a Holding Deed, in {@code sounds.json}. */
        public static final String DEED_SOUND = "estate.deed";

        /** The left edge of what the Estate writes on its paper, from the window's own. */
        public static final int PAGE_LEFT = 14;

        /** The right edge of it. */
        public static final int PAGE_RIGHT = 166;

        /** The middle of the window. */
        public static final int PAGE_MIDDLE = 90;

        /** The top of the Buy button at the foot of a holding's page. */
        public static final int BUY_Y = 188;

        /** How wide that button is. */
        public static final int BUY_WIDTH = 138;

        /** Where the question mark beside it stands. */
        public static final int HELP_X = 158;

        /** Holds constants only: never made. */
        private Income() {}
    }

    /** Fixed values of knowledge sets. */
    public static final class Knowledge {
        /** The file of the knowledge sets. */
        public static final String FILE = "knowledge_sets.json";

        /** The knowledge file a fresh install gets. */
        public static final String SAMPLE =
                """
                {
                  "starter": [
                    "minecraft:cobblestone", "minecraft:dirt", "minecraft:sand", "minecraft:gravel",
                    "#minecraft:logs", "#minecraft:planks", "minecraft:stick", "minecraft:torch",
                    "minecraft:iron_ingot", "minecraft:gold_ingot", "minecraft:coal", "minecraft:redstone"
                  ]
                }
                """;

        /** The set a scroll teaches when it names none. */
        public static final String DEFAULT_SET = "starter";

        /** Holds constants only: never made. */
        private Knowledge() {}
    }

    /** Fixed values of the compasses. */
    public static final class Compass {
        /** The file of the places compasses are sold for. */
        public static final String FILE = "compasses.json";

        /** The compass file a fresh install gets: a compass for each vanilla structure. */
        public static final String SAMPLE =
                """
                {
                  "searchRings": 100,
                  "places": [
                    { "structure": "minecraft:village_plains", "price": 25000,
                     "danger": 0,
                     "residents": ["minecraft:villager", "minecraft:iron_golem", "minecraft:cat"],
                     "loot": ["minecraft:emerald", "minecraft:bread", "minecraft:wheat", "minecraft:iron_ingot", "minecraft:apple"] },
                    { "structure": "minecraft:village_desert", "price": 25000,
                     "danger": 0,
                     "residents": ["minecraft:villager", "minecraft:iron_golem", "minecraft:cat"],
                     "loot": ["minecraft:emerald", "minecraft:bread", "minecraft:cactus", "minecraft:green_dye"] },
                    { "structure": "minecraft:village_savanna", "price": 25000,
                     "danger": 0,
                     "residents": ["minecraft:villager", "minecraft:iron_golem", "minecraft:cat"],
                     "loot": ["minecraft:emerald", "minecraft:bread", "minecraft:wheat_seeds", "minecraft:acacia_sapling"] },
                    { "structure": "minecraft:village_snowy", "price": 25000,
                     "danger": 0,
                     "residents": ["minecraft:villager", "minecraft:iron_golem", "minecraft:cat"],
                     "loot": ["minecraft:emerald", "minecraft:bread", "minecraft:beetroot", "minecraft:snowball", "minecraft:blue_ice"] },
                    { "structure": "minecraft:village_taiga", "price": 25000,
                     "danger": 0,
                     "residents": ["minecraft:villager", "minecraft:iron_golem", "minecraft:cat"],
                     "loot": ["minecraft:emerald", "minecraft:bread", "minecraft:sweet_berries", "minecraft:spruce_log"] },
                    { "structure": "minecraft:desert_pyramid", "price": 50000,
                     "danger": 2,
                     "loot": ["minecraft:diamond", "minecraft:emerald", "minecraft:golden_apple", "minecraft:bone", "minecraft:tnt"] },
                    { "structure": "minecraft:jungle_pyramid", "price": 50000,
                     "danger": 2,
                     "loot": ["minecraft:diamond", "minecraft:emerald", "minecraft:gold_ingot", "minecraft:bamboo", "minecraft:bone"] },
                    { "structure": "minecraft:swamp_hut", "price": 25000,
                     "danger": 2,
                     "residents": ["minecraft:witch", "minecraft:cat"],
                     "loot": ["minecraft:redstone", "minecraft:glowstone_dust", "minecraft:glass_bottle"] },
                    { "structure": "minecraft:igloo", "price": 25000,
                     "danger": 1,
                     "residents": ["minecraft:villager", "minecraft:zombie_villager"],
                     "loot": ["minecraft:golden_apple", "minecraft:emerald", "minecraft:wheat", "minecraft:coal"] },
                    { "structure": "minecraft:ocean_ruin_cold", "price": 25000,
                     "danger": 2,
                     "residents": ["minecraft:drowned"],
                     "loot": ["minecraft:emerald", "minecraft:fishing_rod", "minecraft:map", "minecraft:coal"] },
                    { "structure": "minecraft:ocean_ruin_warm", "price": 25000,
                     "danger": 2,
                     "residents": ["minecraft:drowned"],
                     "loot": ["minecraft:sniffer_egg", "minecraft:emerald", "minecraft:fishing_rod", "minecraft:wheat"],
                     "only": ["minecraft:sniffer_egg"] },
                    { "structure": "minecraft:trail_ruins", "price": 50000,
                     "danger": 1,
                     "loot": ["minecraft:emerald", "minecraft:clay_ball", "minecraft:brick", "minecraft:candle", "minecraft:gold_nugget"] },
                    { "id": "minecraft:ruined_portal", "price": 25000,
                     "danger": 1,
                     "loot": ["minecraft:obsidian", "minecraft:flint_and_steel", "minecraft:golden_apple", "minecraft:gold_ingot", "minecraft:clock"],
                      "structures": ["minecraft:ruined_portal", "minecraft:ruined_portal_desert", "minecraft:ruined_portal_jungle", "minecraft:ruined_portal_mountain", "minecraft:ruined_portal_nether", "minecraft:ruined_portal_ocean", "minecraft:ruined_portal_swamp"] },
                    { "structure": "minecraft:monument", "price": 100000,
                     "danger": 4,
                     "residents": ["minecraft:guardian", "minecraft:elder_guardian"],
                     "loot": ["minecraft:sponge", "minecraft:prismarine_shard", "minecraft:prismarine_crystals", "minecraft:gold_block", "minecraft:cod"],
                     "only": ["minecraft:sponge"] },
                    { "id": "minecraft:shipwreck", "price": 25000,
                     "danger": 1,
                     "residents": ["minecraft:drowned"],
                     "loot": ["minecraft:emerald", "minecraft:iron_ingot", "minecraft:paper", "minecraft:compass", "minecraft:tnt"],
                      "structures": ["minecraft:shipwreck", "minecraft:shipwreck_beached"] },
                    { "structure": "minecraft:buried_treasure", "price": 50000,
                     "danger": 1,
                     "residents": ["minecraft:drowned"],
                     "loot": ["minecraft:heart_of_the_sea", "minecraft:diamond", "minecraft:emerald", "minecraft:iron_ingot", "minecraft:tnt"],
                     "only": ["minecraft:heart_of_the_sea"] },
                    { "structure": "minecraft:ancient_city", "price": 200000,
                     "danger": 5,
                     "residents": ["minecraft:warden"],
                     "loot": ["minecraft:echo_shard", "minecraft:enchanted_golden_apple", "minecraft:diamond_leggings", "minecraft:sculk_catalyst", "minecraft:music_disc_otherside"],
                     "only": ["minecraft:echo_shard"] },
                    { "structure": "minecraft:stronghold", "price": 100000,
                     "danger": 3,
                     "residents": ["minecraft:silverfish"],
                     "loot": ["minecraft:ender_pearl", "minecraft:book", "minecraft:iron_ingot", "minecraft:apple", "minecraft:diamond"] },
                    { "structure": "minecraft:trial_chambers", "price": 100000,
                     "danger": 4,
                     "residents": ["minecraft:breeze", "minecraft:bogged"],
                     "loot": ["minecraft:trial_key", "minecraft:heavy_core", "minecraft:emerald", "minecraft:diamond", "minecraft:wind_charge"],
                     "only": ["minecraft:heavy_core"] },
                    { "id": "minecraft:mineshaft", "price": 25000,
                     "danger": 2,
                     "residents": ["minecraft:cave_spider"],
                     "loot": ["minecraft:rail", "minecraft:iron_ingot", "minecraft:golden_apple", "minecraft:name_tag", "minecraft:torch"],
                      "structures": ["minecraft:mineshaft", "minecraft:mineshaft_mesa"] },
                    { "structure": "minecraft:mansion", "price": 100000,
                     "danger": 4,
                     "residents": ["minecraft:evoker", "minecraft:vindicator", "minecraft:allay"],
                     "loot": ["minecraft:totem_of_undying", "minecraft:diamond_hoe", "minecraft:golden_apple", "minecraft:emerald", "minecraft:bread"],
                     "only": ["minecraft:totem_of_undying"] },
                    { "structure": "minecraft:pillager_outpost", "price": 50000,
                     "danger": 3,
                     "residents": ["minecraft:pillager", "minecraft:allay", "minecraft:iron_golem"],
                     "loot": ["minecraft:crossbow", "minecraft:arrow", "minecraft:iron_ingot", "minecraft:goat_horn", "minecraft:dark_oak_log"],
                     "only": ["minecraft:goat_horn"] },
                    { "structure": "minecraft:fortress", "price": 100000,
                     "danger": 4,
                     "residents": ["minecraft:blaze", "minecraft:wither_skeleton"],
                     "loot": ["minecraft:blaze_rod", "minecraft:nether_wart", "minecraft:diamond", "minecraft:gold_ingot", "minecraft:saddle"],
                     "only": ["minecraft:blaze_rod"] },
                    { "structure": "minecraft:bastion_remnant", "price": 100000,
                     "danger": 4,
                     "residents": ["minecraft:piglin", "minecraft:piglin_brute", "minecraft:hoglin"],
                     "loot": ["minecraft:netherite_upgrade_smithing_template", "minecraft:ancient_debris", "minecraft:gold_block", "minecraft:crossbow", "minecraft:magma_cream"],
                     "only": ["minecraft:netherite_upgrade_smithing_template"] },
                    { "structure": "minecraft:nether_fossil", "price": 25000,
                     "danger": 2,
                     "residents": ["minecraft:skeleton"],
                     "loot": ["minecraft:bone_block"] },
                    { "structure": "minecraft:end_city", "price": 200000,
                     "danger": 5,
                     "residents": ["minecraft:shulker"],
                     "loot": ["minecraft:elytra", "minecraft:shulker_shell", "minecraft:diamond", "minecraft:emerald", "minecraft:gold_ingot"],
                     "only": ["minecraft:elytra", "minecraft:shulker_shell"] }
                  ]
                }
                """;

        /** How long the needle spins before the search, in ticks. */
        public static final int SPIN_TICKS = 20;

        /** Ticks every compass rests after a use. */
        public static final int COOLDOWN_TICKS = 60;

        /** Played to the player whose compass finds a new place. */
        public static final String FOUND_SOUND = "compass.found";

        /** Played to the player whose compass finds nothing. */
        public static final String NOTHING_SOUND = "compass.nothing";

        /** The folder of the compass art, under {@code textures}. */
        public static final String ART_FOLDER = "textures/item/compass/";

        /** The folder of whole models a pack may give a look, under {@code models}. */
        public static final String MODEL_FOLDER = "item/compass";

        /** The item property a whole model picks its needle's frame by, from 0 to 1. */
        public static final String ANGLE_PROPERTY = "angle";

        /** The art used where a look has none of its own. */
        public static final String DEFAULT_LOOK = "default";

        /** Degrees the needle turns each tick while searching. */
        public static final float SPIN_DEGREES = 33.75f;

        /** Where a needle with nothing to point at rests, clockwise from up. */
        public static final float REST_DEGREES = 180f;

        /** How far it sways while resting, in degrees. */
        public static final float REST_SWAY = 8f;

        /** The fewest and most ticks a searching needle spins before it wiggles. */
        public static final int SPIN_LEAST = 8;

        /** The longest a searching needle spins before it wiggles. */
        public static final int SPIN_MOST = 20;

        /** The shortest wiggle, in ticks. */
        public static final int WIGGLE_LEAST = 6;

        /** The longest wiggle, in ticks. */
        public static final int WIGGLE_MOST = 10;

        /** The narrowest sway of a wiggle, in degrees. */
        public static final float SWAY_LEAST = 24f;

        /** The widest sway of a wiggle, in degrees. */
        public static final float SWAY_MOST = 44f;

        /** The speed a needle is flicked with when its search finds nothing, in degrees a tick. */
        public static final float DROP_KICK = 30f;

        /** How much of the way to its target the needle gains speed for each tick. */
        public static final float NEEDLE_PULL = 0.1f;

        /** How much of its speed the needle keeps each tick. */
        public static final float NEEDLE_DAMPING = 0.8f;

        /** The most coin standings the page remembers at once. */
        public static final int STANDINGS_KEPT = 256;

        /** The most needles whose swing is remembered at once. */
        public static final int NEEDLES_KEPT = 256;

        /** The fewest ticks between two answers about the list to one player. */
        public static final int REQUEST_TICKS = 10;

        /** The fewest ticks between two purchases, takes or returns of one player. */
        public static final int ACTION_TICKS = 4;

        /** The Codex tab of the compasses. */
        public static final String TAB = "compasses";

        /** The heading the favourites are listed under, beside their own category. */
        public static final String FAVOURITES = "favourites";

        /** Where the tab sits among the others. */
        public static final int TAB_ORDER = 15;

        /** Height of a category heading in the list, with the gap under it. */
        public static final int HEADING_HEIGHT = 26;

        /** Height of a place's sign, with the gap under it. */
        public static final int SIGN_HEIGHT = 25;

        /** Top of the list, from the top of the window. */
        public static final int LIST_TOP = 65;

        /** Height of the list. */
        public static final int LIST_HEIGHT = 127;

        /** Top of the two picker buttons, from the top of the window. */
        public static final int BUTTON_Y = 46;

        /** Width of a picker button. */
        public static final int BUTTON_WIDTH = 76;

        /** Height of a picker button. */
        public static final int BUTTON_HEIGHT = 16;

        /** Left edges of the source and the dimension button, inside the window. */
        public static final int SOURCE_X = 13, DIMENSION_X = 91;

        /** Top of an open picker, from the top of the window. */
        public static final int PICKER_TOP = 63;

        /** How wide a picker's list is. */
        public static final int PICKER_WIDTH = 118;

        /** Height of one choice. */
        public static final int CHOICE_HEIGHT = 16;

        /** The choices an open picker shows at once. */
        public static final int CHOICES_SHOWN = 7;

        /** The sources listed before the others, which are sorted by name. */
        public static final java.util.List<String> FIRST_SOURCES = java.util.List.of("minecraft");

        /** The dimensions listed before the others, which are sorted by name. */
        public static final java.util.List<String> FIRST_DIMENSIONS =
                java.util.List.of(
                        "minecraft:overworld", "minecraft:the_nether", "minecraft:the_end");

        /** The icon of a category this list does not name. */
        public static final String CATEGORY_ICON = "minecraft:map";

        /** The icon of each category the mod ships. */
        public static final java.util.Map<String, String> CATEGORY_ICONS =
                java.util.Map.of(
                        "favourites", "minecraft:nether_star",
                        "villages", "minecraft:emerald",
                        "temples", "minecraft:gold_ingot",
                        "ruins", "minecraft:brick",
                        "at_sea", "minecraft:heart_of_the_sea",
                        "underground", "minecraft:iron_pickaxe",
                        "strongholds", "minecraft:crossbow");

        /** The icon of a dimension this list does not name. */
        public static final String DIMENSION_ICON = "minecraft:ender_pearl";

        /** What a namespaced id looks like. */
        public static final String ID_PATTERN = "[a-z0-9_.-]+:[a-z0-9_./-]+";

        /** The share of a group, in percent, that earns copper unless the pack says. */
        public static final int DEFAULT_COPPER = 25;

        /** The share of a group, in percent, that earns silver unless the pack says. */
        public static final int DEFAULT_SILVER = 60;

        /** The coin of each metal in the economy's coin font; none borrows silver's shape. */
        public static final java.util.Map<Enums.Metal, String> METAL_GLYPHS =
                java.util.Map.of(
                        Enums.Metal.NONE, "\uE002",
                        Enums.Metal.COPPER, "\uE003",
                        Enums.Metal.SILVER, "\uE002",
                        Enums.Metal.GOLD, "\uE001");

        /** The tint that leaves a coin as it is drawn. */
        public static final int METAL_TINT = 0xFFFFFFFF;

        /** The tint that dulls a coin not yet earned. */
        public static final int NO_METAL_TINT = 0xFF5A4636;

        /** The icon of each source the mod knows. */
        public static final java.util.Map<String, String> SOURCE_ICONS =
                java.util.Map.of("minecraft", "minecraft:grass_block");

        /** The icon of the source button while everything is listed. */
        public static final String EVERYTHING_ICON = "minecraft:book";

        /** The icon of the dimension button while any dimension is listed. */
        public static final String ANYWHERE_ICON = "minecraft:filled_map";

        /** Colours of the letter badge of a source without an icon, picked by its name. */
        public static final java.util.List<Integer> BADGE_COLORS =
                java.util.List.of(
                        0xFF3F6B3A, 0xFF7A2F24, 0xFF34507A, 0xFF6B4A7A, 0xFF8A6A22, 0xFF2C6C68);

        /** The icon of each vanilla dimension. */
        public static final java.util.Map<String, String> DIMENSION_ICONS =
                java.util.Map.of(
                        "minecraft:overworld", "minecraft:oak_sapling",
                        "minecraft:the_nether", "minecraft:netherrack",
                        "minecraft:the_end", "minecraft:end_stone");

        /** The most danger marks a place can have. */
        public static final int MOST_DANGER = 5;

        /** The most creatures or items a place's page shows in a row. */
        public static final int MOST_SHOWN = 6;

        /** Where a place's description starts, from the top of the window. */
        public static final int TEXT_TOP = 64;

        /** Height of one line of words on a place's page. */
        public static final int LINE_HEIGHT = 10;

        /** The most lines a place's description takes. */
        public static final int DESCRIPTION_LINES = 3;

        /** Height of a titled row of pictures on a place's page. */
        public static final int SECTION_HEIGHT = 33;

        /** The least height the button of a place's page sits at. */
        public static final int BUTTON_LOWEST = 190;

        /** Width and height of a picture's slot on a place's page. */
        public static final int SLOT = 20;

        /** From one slot to the next. */
        public static final int SLOT_STEP = 23;

        /** The rights a finding command runs with, as a shop's commands do. */
        public static final int COMMAND_PERMISSION = 4;

        /** How long a search may go without working before it counts as abandoned. */
        public static final int ABANDONED_TICKS = 5;

        /** The share of a tick one search may use, in nanoseconds. */
        public static final long SEARCH_NANOS_PER_TICK = 3_000_000L;

        /** How many rings a search looks through when the file does not say. */
        public static final int DEFAULT_RINGS = 100;

        /** How long a search may take when the file does not say, in seconds. */
        public static final int DEFAULT_SECONDS = 60;

        /** Ticks in a second. */
        public static final int TICKS_PER_SECOND = 20;

        /** The category of a place no one sorted. */
        public static final String OTHER_CATEGORY = "other";

        /** The mod an id without a namespace belongs to. */
        public static final String VANILLA = "minecraft";

        /** The path of the structure tags that sort places into categories. */
        public static final String CATEGORY_TAGS = "compass_category/";

        /** Holds constants only: never made. */
        private Compass() {}
    }

    /** Fixed values of rewards. */
    public static final class Reward {
        /** The file of the rewards. */
        public static final String FILE = "rewards.json";

        /** Ticks between checks of statistics, which are cheap. */
        public static final int STATISTICS_TICKS = 40;

        /** Ticks between checks of saved data, which cost a snapshot. */
        public static final int SAVED_DATA_TICKS = 100;

        /** Ticks between passes; both intervals are multiples of it. */
        public static final int PASS_TICKS = 20;

        /** The mod whose quests show reward progress. */
        public static final String QUEST_MOD = "ftbquests";

        /** Ticks between checks of one quest task. */
        public static final int QUEST_CHECK_TICKS = 100;

        /** Holds constants only: never made. */
        private Reward() {}
    }

    /** Names the whole mod shares. */
    public static final class Mod {
        /** The mod id: the namespace of registry names and the config folder. */
        public static final String MOD_ID = "equivalent_access";

        /** The one logger of the mod. */
        public static final Logger LOG = LoggerFactory.getLogger("EquivalentAccess");

        /** Holds constants only: never made. */
        private Mod() {}
    }

    /** The denominations of the one balance, which is kept in the lowest coin. */
    public static final class Money {
        /** Lowest coins in one default silver. */
        public static final long COPPER_PER_SILVER = 100;

        /** Lowest coins in one default gold. */
        public static final long COPPER_PER_GOLD = 10_000;

        /** The most coins a pack's money has. */
        public static final int MOST_COINS = 4;

        /** The most of one coin that may make the next. */
        public static final int MOST_WORTH = 10_000;

        /** The highest coin's number is shortened past this. */
        public static final long SHORTEN_ABOVE = 9_999;

        /** The coin pictures in the order they lie in the coin picture. */
        public static final java.util.List<String> ICONS =
                java.util.List.of("gold", "silver", "copper", "platinum", "emerald", "diamond");

        /** The character of each coin picture in the coin font. */
        public static final java.util.Map<String, String> GLYPHS =
                java.util.Map.of(
                        "gold", "\uE001",
                        "silver", "\uE002",
                        "copper", "\uE003",
                        "platinum", "\uE004",
                        "emerald", "\uE005",
                        "diamond", "\uE006");

        /** Holds constants only: never made. */
        private Money() {}
    }

    /** Defaults of shop files. */
    public static final class Shop {
        /** The icon of a shop or category that names none. */
        public static final String DEFAULT_ICON = "minecraft:book";

        /** Where a shop's tab goes when its file does not say. */
        public static final int DEFAULT_ORDER = 30;

        /** The fewest ticks between two states sent to one player on request. */
        public static final int REQUEST_TICKS = 4;

        /** A rounding remainder this small does not cost 1 extra. */
        public static final double PRICE_NOISE = 1e-9;

        /** Height of one entry row, in pixels. */
        public static final int ROW_HEIGHT = 26;

        /** Entry rows on one page. */
        public static final int ROWS_PER_PAGE = 6;

        /** Pixels from the top of the window to the row of categories. */
        public static final int CATEGORY_Y = 18;

        /** Height of the row of categories. */
        public static final int CATEGORY_HEIGHT = 14;

        /** Pixels from the top of the window to the first entry. */
        public static final int TOP_Y = 35;

        /** Space left and right of the content. */
        public static final int MARGIN = 9;

        /** Width of a row's buy button. */
        public static final int BUTTON_WIDTH = 64;

        /** Width of the padlock button of a locked row. */
        public static final int LOCKED_BUTTON_WIDTH = 20;

        /** How many stack texts stay parsed; far more than a pack's shops hold. */
        public static final int PARSED_STACKS = 4_096;

        /** Holds constants only: never made. */
        private Shop() {}
    }

    /** Fixed values of summoning. */
    public static final class Summon {
        /** Marks a summoned creature in its saved data, so the mark survives restarts. */
        public static final String SUMMONED_TAG = "equivalent_access_summoned";

        /** Sigils are bought and used in numbers, so a slot holds many. */
        public static final int MAX_STACK = 64;

        /** Holds constants only: never made. */
        private Summon() {}
    }

    /** Limits of trading. */
    public static final class Trade {
        /** Containers inside containers deeper than this are not sold. */
        public static final int DEEPEST_CONTENTS = 8;

        /** Holds constants only: never made. */
        private Trade() {}
    }

    /** The files that price items, and what a missing one is given. */
    public static final class Value {
        /** The most one stack's item can be worth, so that sums never overflow. */
        public static final long MOST_WORTH = Long.MAX_VALUE / 4;

        /** The highest level a list entry is priced at. */
        public static final int MOST_LEVEL = 255;

        /** The most entries read from one stack's list. */
        public static final int MOST_ENTRIES = 1000;

        /** The decimals kept of a level. */
        public static final int LEVEL_DECIMALS = 4;

        /** The folder of the config folder that value reports are written to. */
        public static final String REPORTS_FOLDER = "reports";

        /** How many items without a value a report names in chat. */
        public static final int MOST_MISSING_SHOWN = 20;

        /** The file of item values. */
        public static final String VALUES_FILE = "values.json";

        /** The values file and the folder beside it, without the ending. */
        public static final String VALUES_NAME = "values";

        /** The object of a values file that lists the entries. */
        public static final String VALUES_SECTION = "values";

        /** The file of the economy settings. */
        public static final String ECONOMY_FILE = "economy.json";

        /** What buying costs, as a percentage of the value, when the pack says nothing. */
        public static final int DEFAULT_BUY_PERCENT = 100;

        /** What selling pays, as a percentage of the value, when the pack says nothing. */
        public static final int DEFAULT_SELL_PERCENT = 75;

        /** The highest percentage a pack may set. */
        public static final int LARGEST_PERCENT = 10_000;

        /** The economy settings a pack starts from. */
        public static final String SAMPLE_ECONOMY =
                """
                {
                    "buyPercent": 100,
                    "sellPercent": 75
                }
                """;

        /** The values the mod ships with, inside its jar. */
        public static final String DEFAULT_VALUES = "/equivalent_access/default_values.json";

        /** What a new pack finds in {@code values.json}: no changes. */
        public static final String SAMPLE_VALUES =
                """
                {
                    "values": {}
                }
                """;

        /** Holds constants only: never made. */
        private Value() {}
    }

    /** The voucher tiers. */
    public static final class Voucher {
        /** Tier name to the money a fresh voucher of that tier holds, lowest first. */
        public static final List<Map.Entry<String, Long>> TIERS =
                List.of(
                        Map.entry("bronze", 1_000L),
                        Map.entry("silver", 10_000L),
                        Map.entry("gold", 100_000L),
                        Map.entry("platinum", 1_000_000L),
                        Map.entry("diamond", 10_000_000L));

        /** Holds constants only: never made. */
        private Voucher() {}
    }

    /** Holds the groups only: never made. */
    private Constants() {}
}
