package com.equivalentaccess.core.constants;

import java.util.Map;

/** Limits and fixed rules of trading. */
public final class TradeConstants {
    /** Containers inside containers deeper than this are not sold. */
    public static final int DEEPEST_CONTENTS = 8;

    /** Items that trade as what they were made on. */
    public static final Map<String, String> TRADED_AS =
            Map.of(
                    "minecraft:potion", "minecraft:glass_bottle",
                    "minecraft:splash_potion", "minecraft:glass_bottle",
                    "minecraft:lingering_potion", "minecraft:glass_bottle",
                    "minecraft:tipped_arrow", "minecraft:arrow",
                    "minecraft:enchanted_book", "minecraft:book");

    private TradeConstants() {}
}
