package com.equivalentaccess.features.codex.shop.client;

import com.equivalentaccess.features.codex.client.CodexHost;
import com.equivalentaccess.features.codex.domain.HubTab;
import com.equivalentaccess.features.codex.domain.HubTabs;
import com.equivalentaccess.features.codex.shop.domain.Shop;
import com.equivalentaccess.features.codex.shop.domain.ShopRepository;
import com.equivalentaccess.features.codex.shop.integration.ShopStatePayload;
import net.minecraft.client.Minecraft;

/** One Codex tab per shop file, and routing of the server's state to the right panel. */
public final class ShopClient {
    /** The pack's shops. */
    private final ShopRepository shops;

    /** Where each shop's tab is added. */
    private final HubTabs tabs;

    /** Adds tabs for {@code shops} to {@code tabs}. */
    public ShopClient(ShopRepository shops, HubTabs tabs) {
        this.shops = shops;
        this.tabs = tabs;
    }

    /** The tab id of a shop. */
    static String tabId(String shopId) {
        return "shop:" + shopId;
    }

    /** Registers a tab for every shop file; the client has the same config as the pack. */
    public void register() {
        for (Shop shop : shops.all()) {
            tabs.register(
                    new HubTab(
                            tabId(shop.id()),
                            shop.title(),
                            shop.icon(),
                            shop.order(),
                            host -> new ShopPanel(shop.id())));
        }
    }

    /** Gives a state from the server to the panel of the open Codex window, if any. */
    public void handle(ShopStatePayload state) {
        if (Minecraft.getInstance().screen instanceof CodexHost host
                && host.panel(tabId(state.shopId())) instanceof ShopPanel panel
                && panel.update(state)
                && host.shows(tabId(state.shopId()))) {
            host.rebuild();
        }
    }
}
