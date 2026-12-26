package com.equivalentaccess.features.bestiary.domain;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;

/** The settings of a creature by their names in a file, and whether a layer says each. */
final class SettingNames {
    static final Map<String, Predicate<CreatureOverride>> ALL = all();

    private SettingNames() {}

    private static Map<String, Predicate<CreatureOverride>> all() {
        Map<String, Predicate<CreatureOverride>> names = new LinkedHashMap<>();
        names.put("shown", o -> o.shown().isPresent());
        names.put("sigil", o -> o.sigil().isPresent());
        names.put("price", o -> o.price().isPresent());
        names.put("kills", o -> o.kills().isPresent());
        names.put("boss", o -> o.boss().isPresent());
        names.put("loot", o -> o.loot().isPresent());
        names.put("profitPercent", o -> o.profitPercent().isPresent());
        names.put("keep", o -> !o.keep().isEmpty());
        names.put("codeDrops", o -> o.codeDrops().isPresent());
        names.put("trophy", o -> o.trophy().isPresent());
        names.put("portraitScale", o -> o.portraitScale().isPresent());
        names.put("milestones", o -> o.milestones().isPresent());
        return names;
    }
}
