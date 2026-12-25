package com.equivalentaccess.features.shop.client;

import com.equivalentaccess.features.shop.domain.Shop;
import com.equivalentaccess.features.shop.integration.ShopCatalog;
import com.equivalentaccess.features.shop.integration.ShopPayloads;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.HubTab;
import com.equivalentaccess.shared.codex.HubTabs;
import net.minecraft.client.Minecraft;

/** Client-only: one Codex tab per shop file, and routing the server's state to the right panel. */
public final class ShopClient {
    private ShopClient() {}

    public static String tabId(String shopId) {
        return "shop:" + shopId;
    }

    /**
     * Reads the shop files that ship with the pack (the client has the same config) and registers a
     * tab for each.
     */
    public static void register() {
        for (Shop shop : ShopCatalog.all()) {
            HubTabs.register(
                    new HubTab(
                            tabId(shop.id()),
                            shop.title(),
                            shop.icon(),
                            shop.order(),
                            host -> new ShopPanel(shop.id())));
        }
    }

    public static void handle(ShopPayloads.State state) {
        if (Minecraft.getInstance().screen instanceof CodexHost host
                && host.panel(tabId(state.shopId())) instanceof ShopPanel panel) {
            if (panel.update(state)) host.rebuild();
        }
    }
}
