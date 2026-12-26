package com.equivalentaccess.features.codex.shop.usecases;

import java.util.List;

/** How many entries a shop has, and what does not work: entry ids, "cmd:" and "fact:" names. */
public record CheckShopReport(int total, List<String> problems) {
    /** Keeps its own copies of what it is given. */
    public CheckShopReport {
        problems = List.copyOf(problems);
    }
}
