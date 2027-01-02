package com.equivalentaccess.shared.settings.registries;

import com.equivalentaccess.core.constants.Constants;
import net.minecraft.world.level.GameRules;

/** The section of the Game Rules screen that holds the mod's rules. */
public final class GameRuleCategoryRegistry {
    private GameRuleCategoryRegistry() {}

    /** The section, which {@code GameRuleCategoryMixin} adds. */
    public static GameRules.Category category() {
        return GameRules.Category.valueOf(Constants.Rules.CATEGORY);
    }
}
