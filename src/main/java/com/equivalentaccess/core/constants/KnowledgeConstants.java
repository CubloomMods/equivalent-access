package com.equivalentaccess.core.constants;

/** Fixed values of knowledge sets. */
public final class KnowledgeConstants {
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
    private KnowledgeConstants() {}
}
