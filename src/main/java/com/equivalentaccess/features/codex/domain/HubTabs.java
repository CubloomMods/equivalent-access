package com.equivalentaccess.features.codex.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** The tabs of the Codex. Slices register theirs on the client. */
public final class HubTabs {
    /** Every tab offered, in order. */
    private final List<HubTab> tabs = new ArrayList<>();

    /** Adds a tab, replacing one with the same id. */
    public void register(HubTab tab) {
        tabs.removeIf(t -> t.id().equals(tab.id()));
        tabs.add(tab);
        tabs.sort(Comparator.comparingInt(HubTab::order));
    }

    /** The tabs in the order they are shown. */
    public List<HubTab> all() {
        return List.copyOf(tabs);
    }

    /** The tabs that have something to show right now, in order. */
    public List<HubTab> shown() {
        return tabs.stream().filter(t -> t.shown().getAsBoolean()).toList();
    }

    /** The tab with this id. */
    public Optional<HubTab> find(String id) {
        return tabs.stream().filter(t -> t.id().equals(id)).findFirst();
    }
}
