package com.equivalentaccess.features.codex.game.states;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.domain.states.NewItemsState;
import com.equivalentaccess.features.codex.domain.states.SaleFlightState;
import com.equivalentaccess.features.codex.game.dtos.CatalogEntryDto;
import com.equivalentaccess.features.codex.game.dtos.ItemValueDto;
import com.equivalentaccess.features.codex.game.dtos.ValueRuleDto;
import com.equivalentaccess.features.codex.game.payloads.ConfirmSalePayload;
import com.equivalentaccess.features.codex.game.payloads.MarksPayload;
import com.equivalentaccess.features.codex.game.payloads.ValuesPayload;
import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.domain.entities.FixedValuesEntity;
import com.equivalentaccess.features.economy.domain.entities.ItemValueEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.network.chat.Component;

/** What the server last told this client about its Codex. Holds no authority. */
public final class ClientCodexState {
    /** What can be bought, as last sent. */
    private List<CatalogEntryDto> catalog = List.of();

    /** The sale waiting for the player's answer. */
    private Optional<ConfirmSalePayload> question = Optional.empty();

    /** Counts changes, so that lists are made again. */
    private int revision;

    /** The amount shown after selling. */
    private final SaleFlightState sale = new SaleFlightState();

    /** The pinned item ids. */
    private Set<String> favourites = Set.of();

    /** The locked item ids. */
    private Set<String> locked = Set.of();

    /** Item values, once the server sent them. */
    private Optional<PriceListService> prices = Optional.empty();

    /** Items the player has not looked at yet. */
    private final NewItemsState fresh = new NewItemsState();

    /** The message shown over the grid. */
    private Optional<Component> notice = Optional.empty();

    /** Ticks before the message goes. */
    private int noticeTicks;

    /** How many notices have come. */
    private int notices;

    /** The items that can be bought. */
    public List<CatalogEntryDto> catalog() {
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

    /** A number that grows with each notice, also one that repeats the last. */
    public int notices() {
        return notices;
    }

    /** Counts the notice down by one client tick. */
    public void tick() {
        sale.tick();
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

    /** True when the player put the item first. */
    public boolean isFavourite(String itemId) {
        return favourites.contains(itemId);
    }

    /** True when the player keeps the item from being sold. */
    public boolean isLocked(String itemId) {
        return locked.contains(itemId);
    }

    /** Takes the pins and locks the server sent. */
    public void setMarks(MarksPayload payload) {
        favourites = Set.copyOf(payload.favourites());
        locked = Set.copyOf(payload.locked());
        revision++;
    }

    /** The server's prices, once it has sent them. */
    public Optional<PriceListService> prices() {
        return prices;
    }

    /** Takes the values and percentages the server sent. */
    public void setValues(ValuesPayload payload) {
        List<ValueRuleEntity> rules = payload.rules().stream().map(ValueRuleDto::toEntity).toList();
        Map<String, ItemValueEntity> items =
                payload.items().stream()
                        .collect(
                                Collectors.toMap(
                                        ItemValueDto::itemId, item -> item.toEntity(rules)));
        EconomySettingsEntity settings = new EconomySettingsEntity(payload.sellPercent());
        FixedValuesEntity sent = new FixedValuesEntity(items);
        prices = Optional.of(new PriceListService(sent, () -> settings));
    }

    /** The id this item is locked under. */
    public String lockKey(String itemId) {
        return prices.map(list -> list.lockKey(itemId)).orElse(itemId);
    }

    /** The amount floating after a sale. */
    public SaleFlightState sale() {
        return sale;
    }

    /** The items learned while the window is open. */
    public NewItemsState newItems() {
        return fresh;
    }

    /** Forgets what belonged to a window that closed. */
    public void closed() {
        question = Optional.empty();
        notice = Optional.empty();
        noticeTicks = 0;
        fresh.reset();
        sale.clear();
        catalog = List.of();
        revision++;
    }

    /** Takes a new catalogue and notes what is new in it. */
    public void setCatalog(List<CatalogEntryDto> entries) {
        catalog = List.copyOf(entries);
        fresh.receive(entries.stream().map(CatalogEntryDto::itemId).toList());
        revision++;
    }

    /** Shows a message for a while. */
    public void notify(Component message) {
        notice = Optional.of(message);
        notices++;
        noticeTicks = Constants.Codex.NOTICE_TICKS;
    }

    /** Asks the player about a sale. */
    public void ask(ConfirmSalePayload payload) {
        question = Optional.of(payload);
    }
}
