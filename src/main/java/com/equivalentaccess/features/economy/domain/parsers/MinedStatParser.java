package com.equivalentaccess.features.economy.domain.parsers;

import com.equivalentaccess.core.constants.Constants;
import java.util.Optional;

/**
 * The statistic "mined:&lt;block id&gt;" or "mined:#&lt;block tag&gt;": how often the player has
 * mined that block, or any block of that tag.
 */
public final class MinedStatParser {
    /** Holds functions only: never made. */
    private MinedStatParser() {}

    /** The block id or {@code #tag} when {@code stat} is a mined statistic. */
    public static Optional<String> target(String stat) {
        if (!stat.startsWith(Constants.Condition.MINED_PREFIX)
                || stat.length() == Constants.Condition.MINED_PREFIX.length()) {
            return Optional.empty();
        }
        return Optional.of(stat.substring(Constants.Condition.MINED_PREFIX.length()));
    }

    /** "Iron Ore" for "minecraft:iron_ore", "Logs" for "#minecraft:logs". */
    public static String name(String target) {
        return KilledStatParser.name(target.startsWith("#") ? target.substring(1) : target);
    }
}
