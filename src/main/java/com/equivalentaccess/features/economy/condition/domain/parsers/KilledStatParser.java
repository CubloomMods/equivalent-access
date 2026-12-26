package com.equivalentaccess.features.economy.condition.domain.parsers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.text.formatters.NumberFormatter;
import java.util.Locale;
import java.util.Optional;

/**
 * The statistic "killed:<entity id>", e.g. "killed:mushoku_tensei:goblin": how often the player has
 * defeated that creature (the game's own "killed" statistic). It lets a shop sell something only to
 * those who have faced the creature.
 */
public final class KilledStatParser {

    /** Holds functions only: never made. */
    private KilledStatParser() {}

    /** The entity id when `stat` is a killed statistic. */
    public static Optional<String> entity(String stat) {
        if (!stat.startsWith(Constants.Condition.KILLED_PREFIX)
                || stat.length() == Constants.Condition.KILLED_PREFIX.length())
            return Optional.empty();
        return Optional.of(stat.substring(Constants.Condition.KILLED_PREFIX.length()));
    }

    /** "Goblin" for "mushoku_tensei:goblin". */
    public static String name(String entityId) {
        String path = entityId.substring(entityId.indexOf(':') + 1);
        StringBuilder out = new StringBuilder();
        for (String word : path.split("_", -1)) {
            if (word.isEmpty()) continue;
            if (out.length() > 0) out.append(' ');
            out.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
        }
        return out.toString();
    }

    /**
     * "defeating Goblin once" or "defeating Goblin 3 times": what a requirement of `value` kills
     * asks for.
     */
    public static String describe(String entityId, long value) {
        return "defeating "
                + name(entityId)
                + (value == 1 ? " once" : " " + NumberFormatter.full(value) + " times");
    }

    /** The short form, such as "Defeat Goblin x3". */
    public static String brief(String entityId, long value) {
        return "Defeat " + name(entityId) + (value == 1 ? "" : " x" + value);
    }
}
