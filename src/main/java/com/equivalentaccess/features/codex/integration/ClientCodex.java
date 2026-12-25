package com.equivalentaccess.features.codex.integration;

import com.equivalentaccess.core.constants.CodexConstants;
import com.equivalentaccess.features.codex.domain.NewItems;
import com.equivalentaccess.features.value.domain.EconomySettings;
import com.equivalentaccess.features.value.domain.PriceList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.network.chat.Component;

/** What the server last told this client about its Codex. Holds no authority. */
public final class ClientCodex {
    private List<CatalogEntry> catalog = List.of();
    private Optional<ConfirmSalePayload> question = Optional.empty();
    private int revision;
    private Optional<PriceList> prices = Optional.empty();
    private final NewItems fresh = new NewItems();
    private Optional<Component> notice = Optional.empty();
    private int noticeTicks;

    /** The items that can be bought. */
    public List<CatalogEntry> catalog() {
        return catalog;
    }

    /** A number that grows whenever the catalog changes. */
    public int revision() {
        return revision;
    }

    /** Why the last trade did not happen, for a few seconds. */
    public Optional<Component> notice() {
        return notice;
    }

    /** Counts the notice down by one client tick. */
    public void tick() {
        if (noticeTicks > 0 && --noticeTicks == 0) notice = Optional.empty();
    }

    /** The sale waiting for an answer in this menu. */
    public Optional<ConfirmSalePayload> question(int containerId) {
        return question.filter(q -> q.containerId() == containerId);
    }

    /** Drops the question once it is answered. */
    public void answered() {
        question = Optional.empty();
    }

    /** The server's prices, once it has sent them. */
    public Optional<PriceList> prices() {
        return prices;
    }

    void setValues(ValuesPayload payload) {
        Map<String, Long> values =
                payload.values().stream()
                        .collect(Collectors.toMap(ValueLine::itemId, ValueLine::value));
        EconomySettings settings = new EconomySettings(payload.buyPercent(), payload.sellPercent());
        prices = Optional.of(new PriceList(() -> values, () -> settings));
    }

    /** The items learned while the window is open. */
    public NewItems newItems() {
        return fresh;
    }

    /** Forgets what belonged to a window that closed. */
    public void closed() {
        question = Optional.empty();
        notice = Optional.empty();
        noticeTicks = 0;
        fresh.reset();
        catalog = List.of();
        revision++;
    }

    void setCatalog(List<CatalogEntry> entries) {
        catalog = List.copyOf(entries);
        fresh.receive(entries.stream().map(CatalogEntry::itemId).toList());
        revision++;
    }

    void notify(Component message) {
        notice = Optional.of(message);
        noticeTicks = CodexConstants.NOTICE_TICKS;
    }

    void ask(ConfirmSalePayload payload) {
        question = Optional.of(payload);
    }
}
