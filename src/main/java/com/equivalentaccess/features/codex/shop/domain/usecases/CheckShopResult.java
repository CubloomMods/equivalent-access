package com.equivalentaccess.features.codex.shop.domain.usecases;

import java.util.List;

/** How many entries a shop has, and what does not work: entry ids, "cmd:" and "fact:" names. */
public record CheckShopResult(int total, List<String> problems) {
    /** Keeps its own copies of what it is given. */
    public CheckShopResult {
        problems = List.copyOf(problems);
    }
}
