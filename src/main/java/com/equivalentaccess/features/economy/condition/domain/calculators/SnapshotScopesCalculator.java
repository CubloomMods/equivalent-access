package com.equivalentaccess.features.economy.condition.domain.calculators;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import java.util.Collection;

/**
 * Mod attachments are saved under one key, and serialising only those is much cheaper than
 * serialising the whole player. Paths that start with that key read the same values either way.
 */
public final class SnapshotScopesCalculator {
    /** Holds functions only: never made. */
    private SnapshotScopesCalculator() {}

    /** ATTACHMENTS when there is at least one path and every path is inside that key; else FULL. */
    public static Enums.SnapshotScope of(Collection<String> paths) {
        if (paths.isEmpty()) return Enums.SnapshotScope.FULL;
        for (String path : paths) {
            if (!insideAttachments(path)) return Enums.SnapshotScope.FULL;
        }
        return Enums.SnapshotScope.ATTACHMENTS;
    }

    /** True when the path starts with the attachments key as a whole segment. */
    static boolean insideAttachments(String path) {
        String key = Constants.Condition.ATTACHMENTS_KEY;
        if (!path.startsWith(key)) return false;
        if (path.length() == key.length()) return true;
        char next = path.charAt(key.length());
        return next == '.' || next == '[' || next == '{';
    }
}
