package com.equivalentaccess.features.codex.domain.entities;

import com.equivalentaccess.core.constants.Enums.CodexWay;

/** Which ways into the Codex the pack leaves on. */
public record AccessSettingsEntity(boolean table, boolean tablet, boolean key) {
    /** Whether the Codex may be opened, and stay open, by {@code way}. */
    public boolean allows(CodexWay way) {
        return switch (way) {
            case TABLE -> table;
            case TABLET -> tablet;
            case KEY -> key;
        };
    }
}
