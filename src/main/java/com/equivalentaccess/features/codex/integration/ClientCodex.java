package com.equivalentaccess.features.codex.integration;

import java.util.List;
import java.util.Optional;

/** What the server last told this client about its Codex. Holds no authority. */
public final class ClientCodex {
    private List<CatalogEntry> catalog = List.of();
    private Optional<ConfirmSalePayload> question = Optional.empty();
    private int revision;

    /** The items that can be bought. */
    public List<CatalogEntry> catalog() {
        return catalog;
    }

    /** A number that grows whenever the catalog changes. */
    public int revision() {
        return revision;
    }

    /** The sale waiting for an answer in this menu. */
    public Optional<ConfirmSalePayload> question(int containerId) {
        return question.filter(q -> q.containerId() == containerId);
    }

    /** Drops the question once it is answered. */
    public void answered() {
        question = Optional.empty();
    }

    void setCatalog(List<CatalogEntry> entries) {
        catalog = List.copyOf(entries);
        revision++;
    }

    void ask(ConfirmSalePayload payload) {
        question = Optional.of(payload);
    }
}
