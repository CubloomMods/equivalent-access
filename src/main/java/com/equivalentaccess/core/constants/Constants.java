package com.equivalentaccess.core.constants;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Every named constant of the mod, one group for each area. */
public final class Constants {
    /** The mod's commands. */
    public static final class Command {
        /** The word every command starts with. */
        public static final String ROOT = "equivalentaccess";

        /** The short form of the root. */
        public static final String ALIAS = "eqa";

        /** The permission level a command needs: an operator's. */
        public static final int PERMISSION = 2;

        /** Holds constants only: never made. */
        private Command() {}
    }

    /** Fixed values and built-in choices of the Bestiary. */
    public static final class Bestiary {
        /** The file of the shared rules. */
        public static final String RULES_FILE = "bestiary/settings.json";

        /** The largest pricePercent a creature takes. */
        public static final int MOST_PRICE_PERCENT = 10_000;

        /** The folder of the creature files, one per creature under its mod's folder. */
        public static final String CREATURE_FOLDER = "bestiary/creatures";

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

        /** The tab id of the Bestiary. */
        public static final String TAB = "bestiary";

        /** Where the tab stands: after the collection. */
        public static final int TAB_ORDER = 5;

        /** The file the mod writes every creature's current settings to. */
        public static final String REFERENCE_FILE = "bestiary_reference.json";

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

        /** A mouse position over nothing, for what lies behind an open question. */
        public static final int NO_MOUSE = -10_000;

        /** The widest words of the tag that says why a trade failed. */
        public static final int NOTICE_TEXT_WIDTH = 140;

        /** The space between that tag and the mouse. */
        public static final int NOTICE_GAP = 6;

        /** The least space between that tag and the screen's edge. */
        public static final int NOTICE_EDGE = 2;

        /** The words of a sale refused by a lock, which get a padlock. */
        public static final String LOCKED_NOTICE_KEY =
                "message.equivalent_access.trade_item_locked";

        /** Client ticks that tag stays. */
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

        /** How wide the panel beside the window is. */
        public static final int PANEL_WIDTH = 136;

        /** The room between the window and the panel. */
        public static final int PANEL_GAP = 4;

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

        /** Where the mod's defaults lie inside it, in the layout of the config folder. */
        public static final String SHIPPED_DEFAULTS_ROOT = "/equivalent_access/config/";

        /** The files of the mod's defaults, by their name in the config folder. */
        public static final java.util.List<String> SHIPPED_DEFAULTS =
                java.util.List.of(
                        "chat_filters.json",
                        "economy/values.json",
                        "bestiary/settings.json",
                        "chronicle/stories.json",
                        "compasses/places.json",
                        "rewards/rewards.json",
                        "rewards/knowledge_sets.json",
                        "skills/body.json",
                        "skills/blade.json",
                        "skills/craft.json",
                        "skills/road.json",
                        "skills/sea.json",
                        "skills/wild.json");

        /** The files and settings the mod reads, which the check command compares with. */
        public static final String KNOWN_NAMES = "/equivalent_access/built_in/known_names.json";

        /** The largest percentage a world setting takes. */
        public static final int MOST_PERCENT = 1000;

        /** The largest part of the buy price that a sale pays, in percent. */
        public static final int MOST_SELL_PERCENT = 100;

        /** The percentage that leaves a pack's numbers as they are. */
        public static final int UNCHANGED_PERCENT = 100;

        /** The file of the config folder that turns every default off. */
        public static final String DEFAULTS_SWITCH_FILE = "defaults.json";

        /** Where the mod writes a readable copy of its defaults. */
        public static final String DEFAULTS_COPY_FOLDER = "generated/defaults";

        /** Where the example files lie in the mod. */
        public static final String SHIPPED_EXAMPLES_ROOT = "/equivalent_access/examples/";

        /** The example files, by the name they would have in the config folder. */
        public static final java.util.List<String> SHIPPED_EXAMPLES =
                java.util.List.of("bestiary/creatures/minecraft/blaze.json", "shops/building.json");

        /** Where the mod writes the examples to copy from; it never reads them there. */
        public static final String EXAMPLES_COPY_FOLDER = "generated/examples";

        /** Holds constants only: never made. */
        private Config() {}
    }

    /** Names, defaults and samples of the income feature. */
    public static final class Income {
        /** The file of the stories. */
        public static final String FILE = "chronicle/stories.json";

        /** The icon of a story that names none. */
        public static final String DEFAULT_ICON = "minecraft:gold_ingot";

        /** No price or income goes past this, so that sums of them cannot wrap around. */
        public static final long MOST_AMOUNT = Long.MAX_VALUE / 4;

        /** How much more each further story costs when the file does not say. */
        public static final double DEFAULT_COST_GROWTH = 1.15;

        /** Passive income is paid once a second. */
        public static final int TICKS_PER_PAYOUT = 20;

        /** How long a story fills before it stops, unless the pack says otherwise. */
        public static final int DEFAULT_CAP_MINUTES = 120;

        /** How many the middle seal buys, unless the pack says otherwise. */
        public static final int DEFAULT_BULK = 10;

        /** The most one purchase buys, unless the pack says otherwise. */
        public static final int DEFAULT_MOST_PER_PURCHASE = 1_000;

        /** The most a pack may let one purchase buy, as every price is worked out. */
        public static final int LARGEST_PURCHASE = 10_000;

        /** The stories named in the hover over "Collect all", unless the pack says otherwise. */
        public static final int DEFAULT_LISTED = 8;

        /** The most stories that hover may name, so that it fits a screen. */
        public static final int LARGEST_LISTED = 20;

        /** Game ticks in a minute. */
        public static final long TICKS_PER_MINUTE = 20L * 60L;

        /** The tab id of the Chronicle. */
        public static final String CHRONICLE_TAB = "chronicle";

        /** Where the Chronicle tab goes in the tab row. */
        public static final int CHRONICLE_TAB_ORDER = 10;

        /** The height of one story on the index, the gap under its card included. */
        public static final int ROW_HEIGHT = 25;

        /** The left edge of a story's card on the index. */
        public static final int CARD_LEFT = 10;

        /** How wide that card is. */
        public static final int CARD_WIDTH = 160;

        /** Where a story's name starts on its card. */
        public static final int NAME_LEFT = 35;

        /** Story rows on one page. */
        public static final int ROWS_PER_PAGE = 5;

        /** Pixels from the top of the window to the first row. */
        public static final int FIRST_ROW_Y = 36;

        /** How long a purchase or collection is waited for; a refused one is forgotten after it. */
        public static final int ANSWER_TICKS = 40;

        /** The longest wait still told in minutes. */
        public static final long LONGEST_IN_MINUTES = 90;

        /** The longest wait still told in hours. */
        public static final long LONGEST_IN_HOURS = 48;

        /** The scene of a story that names none, or one no resource pack has. */
        public static final String DEFAULT_SCENE = "equivalent_access:workshop";

        /** The numbers owned at which a scene grows, for a story without tiers. */
        public static final List<Integer> SCENE_STEPS = List.of(10, 25, 50);

        /** How long one tick of the game lasts. */
        public static final int MILLIS_PER_TICK = 50;

        /** A scene picture's width. */
        public static final int SCENE_WIDTH = 152;

        /** A scene picture's height. */
        public static final int SCENE_HEIGHT = 52;

        /** The sound of a seal coming down, in {@code sounds.json}. */
        public static final String STAMP_SOUND = "chronicle.stamp";

        /** The sound of collecting, in {@code sounds.json}. */
        public static final String COLLECT_SOUND = "coins";

        /** The sound of a story filling up, in {@code sounds.json}. */
        public static final String FULL_SOUND = "chronicle.full";

        /** The fewest ticks between two answers to a client asking how its chronicle stands. */
        public static final int REQUEST_TICKS = 10;

        /**
         * The fewest ticks between two purchases or collections answered for one player. One, so
         * that a click made as soon as the last was answered is not dropped and left waiting.
         */
        public static final int ACTION_TICKS = 1;

        /** The sound of signing a Keepsake, in {@code sounds.json}. */
        public static final String KEEPSAKE_SOUND = "chronicle.keepsake";

        /** The left edge of what the Chronicle writes on its paper, from the window's own. */
        public static final int PAGE_LEFT = 14;

        /** The right edge of it. */
        public static final int PAGE_RIGHT = 166;

        /** The middle of the window. */
        public static final int PAGE_MIDDLE = 90;

        /** The top of the Buy button at the foot of a story's page. */
        public static final int BUY_Y = 188;

        /** How wide that button is. */
        public static final int BUY_WIDTH = 138;

        /** Where the question mark beside it stands. */
        public static final int HELP_X = 158;

        /** Holds constants only: never made. */
        private Income() {}
    }

    /** Fixed values of coin vouchers. */
    public static final class Voucher {
        /** The sound of banking a voucher, in {@code sounds.json}. */
        public static final String USE_SOUND = "voucher.use";

        /** Holds constants only: never made. */
        private Voucher() {}
    }

    /** Fixed values of knowledge sets. */
    public static final class Knowledge {
        /** The file of the knowledge sets. */
        public static final String FILE = "rewards/knowledge_sets.json";

        /** The sound of reading a scroll, in {@code sounds.json}. */
        public static final String USE_SOUND = "scroll.use";

        /** The set a scroll teaches when it names none. */
        public static final String DEFAULT_SET = "starter";

        /** Holds constants only: never made. */
        private Knowledge() {}
    }

    /** Fixed values of the compasses. */
    public static final class Compass {
        /** The file of the places compasses are sold for. */
        public static final String FILE = "compasses/places.json";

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
        public static final String FILE = "rewards/rewards.json";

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

    /** Fixed values of the mod's game rules. */
    public static final class Rules {
        /** The name of the mod's section of the Game Rules screen, as the enum constant. */
        public static final String CATEGORY = "EQUIVALENT_ACCESS";

        /** The translation key of that section. */
        public static final String CATEGORY_KEY = "gamerule.category.equivalent_access";

        /** The rule and config entry that switches the Codex Table. */
        public static final String CODEX_TABLE = "codexTable";

        /** The same for the Codex Tablet. */
        public static final String CODEX_TABLET = "codexTablet";

        /** The same for the Codex key. */
        public static final String CODEX_KEY = "codexKey";

        /** The rule and config entry that switches the Estate feature. */
        public static final String ESTATE = "estateEnabled";

        /** The rule and config entry that switches the Bestiary feature. */
        public static final String BESTIARY = "bestiaryEnabled";

        /** The rule and config entry that switches the Skills feature. */
        public static final String SKILLS = "skillsEnabled";

        /** The rule and config entry that switches the Compasses feature. */
        public static final String COMPASSES = "compassesEnabled";

        /** The rule and config entry of what selling pays. */
        public static final String SELL_PERCENT = "sellPercent";

        /** The same for what stories earn. */
        public static final String ESTATE_INCOME = "estateIncome";

        /** The same for what sigils cost. */
        public static final String SIGIL_PRICE = "sigilPrice";

        private Rules() {}
    }

    /** Fixed values of summoning. */
    public static final class Summon {
        /** Marks a summoned creature in its saved data, so the mark survives restarts. */
        public static final String SUMMONED_TAG = "equivalent_access_summoned";

        /** The game rule that lets summoned creatures damage blocks. */
        public static final String DAMAGE_RULE = "summonedCreaturesDamageBlocks";

        /** The sound of a sigil summoning, in {@code sounds.json}. */
        public static final String USE_SOUND = "sigil.use";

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
        public static final String REPORTS_FOLDER = "generated/reports";

        /** How many items without a value a report names in chat. */
        public static final int MOST_MISSING_SHOWN = 20;

        /** The file of item values. */
        public static final String VALUES_FILE = "economy/values.json";

        /** The values file and the folder beside it, without the ending. */
        public static final String VALUES_NAME = "economy/values";

        /** The object of a values file that lists the entries. */
        public static final String VALUES_SECTION = "values";

        /** The file of the economy settings. */
        public static final String ECONOMY_FILE = "economy/settings.json";

        /** What selling pays, as a percentage of the value, when the pack says nothing. */
        public static final int DEFAULT_SELL_PERCENT = 75;

        /** The highest percentage a pack may set. */
        public static final int LARGEST_PERCENT = 10_000;

        /** The values the mod ships with, inside its jar. */
        public static final String DEFAULT_VALUES = "/equivalent_access/built_in/item_values.json";

        /** What no values file at all stands for. */
        public static final String NO_VALUES = "{\"values\": {}}";

        /** The vouchers the mod ships, each tier with its money. */
        public static final String VOUCHERS = "/equivalent_access/built_in/vouchers.json";

        /** The folder of the config folder that holds what the mod writes. */
        public static final String GENERATED_FOLDER = "generated";

        /** Holds constants only: never made. */
        private Value() {}
    }

    /** Holds the groups only: never made. */
    private Constants() {}
}
