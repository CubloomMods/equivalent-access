package com.equivalentaccess.features.codex.shop.client.handlers;

import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.domain.entities.HubTabEntity;
import com.equivalentaccess.features.codex.domain.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.shop.client.screens.ShopScreen;
import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntity;
import com.equivalentaccess.features.codex.shop.domain.repositories.ShopRepository;
import com.equivalentaccess.features.codex.shop.game.payloads.ShopStatePayload;
import net.minecraft.client.Minecraft;

/** One Codex tab per shop file, and routing of the server's state to the right panel. */
public final class ShopTabHandler {
    /** The pack's shops. */
    private final ShopRepository shops;

    /** Where each shop's tab is added. */
    private final HubTabsRegistry tabs;

    /** Adds tabs for {@code shops} to {@code tabs}. */
    public ShopTabHandler(ShopRepository shops, HubTabsRegistry tabs) {
        this.shops = shops;
        this.tabs = tabs;
    }

    /** The tab id of a shop. */
    static String tabId(String shopId) {
        return "shop:" + shopId;
    }

    /** Registers a tab for every shop file; the client has the same config as the pack. */
    public void register() {
        for (ShopEntity shop : shops.all()) {
            tabs.register(
                    new HubTabEntity(
                            tabId(shop.id()),
                            shop.title(),
                            shop.icon(),
                            shop.order(),
                            host -> new ShopScreen(shop.id())));
        }
    }

    /** Gives a state from the server to the panel of the open Codex window, if any. */
    public void handle(ShopStatePayload state) {
        if (Minecraft.getInstance().screen instanceof CodexHostScreen host
                && host.panel(tabId(state.shopId())) instanceof ShopScreen panel
                && panel.update(state)
                && host.shows(tabId(state.shopId()))) {
            host.rebuild();
        }
    }
}
