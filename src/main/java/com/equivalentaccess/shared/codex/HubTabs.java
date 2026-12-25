package com.equivalentaccess.shared.codex;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Client-side registry of Codex tabs (Exchange, Estate, Library...). Slices register theirs in
 * registerClient.
 */
public final class HubTabs {
    private static final List<HubTab> TABS = new ArrayList<>();

    private HubTabs() {}

    public static void register(HubTab tab) {
        TABS.removeIf(t -> t.id().equals(tab.id()));
        TABS.add(tab);
        TABS.sort(Comparator.comparingInt(HubTab::order));
    }

    public static List<HubTab> all() {
        return List.copyOf(TABS);
    }

    public static Optional<HubTab> find(String id) {
        return TABS.stream().filter(t -> t.id().equals(id)).findFirst();
    }
}
