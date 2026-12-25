package com.equivalentaccess.features.condition.domain;

import java.util.Collection;

/**
 * How much of a player's saved data a set of fact paths needs. Mod attachments are saved under one
 * key, and serialising only those is much cheaper than serialising the whole player (inventory,
 * ender chest and all). The attachments part of both is identical, so paths that start with that
 * key read the same values either way.
 */
public enum SnapshotScope {
    ATTACHMENTS,
    FULL;

    public static final String ATTACHMENTS_KEY = "neoforge:attachments";

    /**
     * ATTACHMENTS when there is at least one path and every path is inside the attachments key;
     * FULL otherwise.
     */
    public static SnapshotScope of(Collection<String> paths) {
        if (paths.isEmpty()) return FULL;
        for (String path : paths) {
            if (!insideAttachments(path)) return FULL;
        }
        return ATTACHMENTS;
    }

    static boolean insideAttachments(String path) {
        if (!path.startsWith(ATTACHMENTS_KEY)) return false;
        if (path.length() == ATTACHMENTS_KEY.length()) return true;
        char next = path.charAt(ATTACHMENTS_KEY.length());
        return next == '.' || next == '[' || next == '{';
    }
}
