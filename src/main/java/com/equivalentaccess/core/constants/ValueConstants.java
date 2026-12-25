package com.equivalentaccess.core.constants;

/** The files that price items, and what a missing one is given. */
public final class ValueConstants {
    /** The file of item values. */
    public static final String VALUES_FILE = "values.json";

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

    /** The values a pack starts from: common vanilla materials, in copper. */
    public static final String SAMPLE_VALUES =
            """
            {
                "values": {
                    "minecraft:cobblestone": 1,
                    "minecraft:stone": 1,
                    "minecraft:dirt": 1,
                    "minecraft:grass_block": 1,
                    "minecraft:sand": 1,
                    "minecraft:red_sand": 1,
                    "minecraft:gravel": 4,
                    "minecraft:netherrack": 1,
                    "minecraft:end_stone": 1,
                    "minecraft:cobbled_deepslate": 2,
                    "minecraft:andesite": 16,
                    "minecraft:diorite": 16,
                    "minecraft:granite": 16,
                    "minecraft:tuff": 4,
                    "minecraft:basalt": 4,
                    "minecraft:blackstone": 4,
                    "minecraft:obsidian": 64,
                    "minecraft:glass": 1,
                    "minecraft:clay_ball": 16,
                    "minecraft:flint": 4,
                    "minecraft:oak_log": 32,
                    "minecraft:spruce_log": 32,
                    "minecraft:birch_log": 32,
                    "minecraft:jungle_log": 32,
                    "minecraft:acacia_log": 32,
                    "minecraft:dark_oak_log": 32,
                    "minecraft:mangrove_log": 32,
                    "minecraft:cherry_log": 32,
                    "minecraft:oak_planks": 8,
                    "minecraft:stick": 4,
                    "minecraft:coal": 128,
                    "minecraft:charcoal": 32,
                    "minecraft:raw_copper": 128,
                    "minecraft:copper_ingot": 128,
                    "minecraft:raw_iron": 256,
                    "minecraft:iron_ingot": 256,
                    "minecraft:iron_nugget": 29,
                    "minecraft:iron_block": 2304,
                    "minecraft:raw_gold": 2048,
                    "minecraft:gold_ingot": 2048,
                    "minecraft:gold_nugget": 228,
                    "minecraft:gold_block": 18432,
                    "minecraft:redstone": 64,
                    "minecraft:glowstone_dust": 384,
                    "minecraft:lapis_lazuli": 864,
                    "minecraft:quartz": 256,
                    "minecraft:amethyst_shard": 32,
                    "minecraft:diamond": 8192,
                    "minecraft:diamond_block": 73728,
                    "minecraft:emerald": 16384,
                    "minecraft:netherite_scrap": 12288,
                    "minecraft:netherite_ingot": 57344,
                    "minecraft:wheat": 24,
                    "minecraft:wheat_seeds": 16,
                    "minecraft:carrot": 64,
                    "minecraft:potato": 64,
                    "minecraft:sugar_cane": 32,
                    "minecraft:apple": 128,
                    "minecraft:bread": 72,
                    "minecraft:string": 12,
                    "minecraft:feather": 48,
                    "minecraft:leather": 64,
                    "minecraft:bone": 144,
                    "minecraft:gunpowder": 192,
                    "minecraft:rotten_flesh": 32,
                    "minecraft:spider_eye": 128,
                    "minecraft:ender_pearl": 1024,
                    "minecraft:blaze_rod": 1536,
                    "minecraft:slime_ball": 32
                }
            }
            """;

    private ValueConstants() {}
}
