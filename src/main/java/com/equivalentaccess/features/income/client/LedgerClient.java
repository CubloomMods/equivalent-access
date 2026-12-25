package com.equivalentaccess.features.income.client;

import com.equivalentaccess.features.income.integration.LedgerPayloads;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.HubTab;
import com.equivalentaccess.shared.codex.HubTabs;
import net.minecraft.client.Minecraft;

/** The Estate tab, and routing of the server's state to its panel. */
public final class LedgerClient {
    /** The tab id of the Estate. */
    public static final String TAB_ID = "estate";

    /** Adds the Estate tab. */
    public void register(HubTabs tabs) {
        tabs.register(
                new HubTab(
                        TAB_ID,
                        "tab.equivalent_access.estate",
                        "equivalent_access:generator_deed",
                        10,
                        host -> new EstatePanel()));
    }

    /** Gives a state from the server to the panel of the open Codex window, if any. */
    public void handle(LedgerPayloads.State state) {
        if (Minecraft.getInstance().screen instanceof CodexHost host
                && host.panel(TAB_ID) instanceof EstatePanel panel
                && panel.update(state)) {
            host.rebuild();
        }
    }
}
