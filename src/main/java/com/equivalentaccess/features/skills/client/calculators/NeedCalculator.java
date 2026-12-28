package com.equivalentaccess.features.skills.client.calculators;

import com.equivalentaccess.features.codex.domain.entities.CodexThemeEntity;
import com.equivalentaccess.features.economy.domain.parsers.KilledStatParser;
import com.equivalentaccess.features.economy.domain.parsers.MinedStatParser;
import com.equivalentaccess.features.skills.domain.entities.NeedEntity;
import java.util.Set;

/** How one requirement's line looks: its icon, the wording of its name and its numbers. */
public final class NeedCalculator {
    /** The statistics that are copper and are written as coins. */
    private static final Set<String> COPPER = Set.of("coins", "earned", "income");

    /** The statistics the mod has a name for. */
    private static final Set<String> NAMED =
            Set.of("coins", "earned", "income", "holdings", "killed", "walked");

    /** Holds functions only: never made. */
    private NeedCalculator() {}

    /** Whether the numbers are copper. */
    public static boolean isCoins(NeedEntity need) {
        return COPPER.contains(need.subject());
    }

    /** What is had, never shown above what is needed. */
    public static long have(NeedEntity need) {
        return Math.min(need.have(), need.need());
    }

    /** The last part of the wording's key, empty when the name is not a wording of the mod. */
    public static String key(NeedEntity need) {
        if (need.subject().equals("rank")) return "need.seal";
        return NAMED.contains(need.subject()) ? "need." + need.subject() : "";
    }

    /** The item of the line, as an id or a stack's JSON, with the theme's picks. */
    public static String icon(NeedEntity need, CodexThemeEntity theme) {
        String own = icon(need);
        if (!need.icon().isEmpty()) return own;
        String subject = need.subject();
        if (KilledStatParser.entity(subject).isPresent()) return own;
        if (MinedStatParser.target(subject).isPresent()) {
            boolean tag = MinedStatParser.target(subject).get().startsWith("#");
            return tag ? theme.icon("need.mined_tag", own) : own;
        }
        return theme.icon("need." + subject, own);
    }

    /** The item of the line when no theme says otherwise. */
    public static String icon(NeedEntity need) {
        if (!need.icon().isEmpty()) return need.icon();
        String subject = need.subject();
        if (KilledStatParser.entity(subject).isPresent()) {
            return KilledStatParser.entity(subject).get() + "_spawn_egg";
        }
        if (MinedStatParser.target(subject).isPresent()) {
            String target = MinedStatParser.target(subject).get();
            return target.startsWith("#") ? "minecraft:iron_pickaxe" : target;
        }
        return switch (subject) {
            case "coins" -> "minecraft:gold_ingot";
            case "earned" -> "minecraft:chest";
            case "income" -> "minecraft:clock";
            case "holdings" -> "equivalent_access:holding_deed";
            case "killed" -> "minecraft:iron_sword";
            case "walked" -> "minecraft:leather_boots";
            case "rank" -> "minecraft:writable_book";
            default -> "minecraft:book";
        };
    }
}
