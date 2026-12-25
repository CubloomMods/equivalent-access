package com.equivalentaccess.features.income.client;

import com.equivalentaccess.features.income.integration.LedgerPayloads;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.HubTab;
import com.equivalentaccess.shared.codex.HubTabs;
import net.minecraft.client.Minecraft;

/** Client-only: the Estate tab, and routing the server's state to its panel. */
public final class LedgerClient {
    public static final String TAB_ID = "estate";

    public void register() {
        HubTabs.register(
                new HubTab(
                        TAB_ID,
                        "tab.equivalent_access.estate",
                        "equivalent_access:generator_deed",
                        10,
                        host -> new EstatePanel()));
    }

    /**
     * Called when the server sends a state: hand it to the Estate panel of the open Codex window,
     * if any.
     */
    public static void handle(LedgerPayloads.State state) {
        if (Minecraft.getInstance().screen instanceof CodexHost host
                && host.panel(TAB_ID) instanceof EstatePanel panel) {
            if (panel.update(state)) host.rebuild();
        }
    }
}
