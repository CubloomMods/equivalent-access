package com.equivalentaccess.features.codex.domain.entities;

import com.equivalentaccess.core.constants.Enums.CodexRecipe;
import com.equivalentaccess.core.constants.Enums.CodexWay;

/** Which ways into the Codex the world leaves on. */
public record AccessSettingsEntity(boolean table, boolean tablet, boolean key) {
    /** Whether the Codex may be opened, and stay open, by {@code way}. */
    public boolean allows(CodexWay way) {
        return switch (way) {
            case TABLE -> table;
            case TABLET -> tablet;
            case KEY -> key;
        };
    }

    /** Whether the recipe works; one of the two tablet recipes does while the tablet is on. */
    public boolean crafts(CodexRecipe recipe) {
        return switch (recipe) {
            case TABLE -> table;
            case TABLET_FROM_TABLE -> tablet && table;
            case TABLET_ALONE -> tablet && !table;
        };
    }
}
