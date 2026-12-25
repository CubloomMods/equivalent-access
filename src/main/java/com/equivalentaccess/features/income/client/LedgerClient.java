package com.equivalentaccess.features.income.client;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.integration.LedgerStatePayload;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.HubTab;
import com.equivalentaccess.shared.codex.HubTabs;
import net.minecraft.client.Minecraft;

/** The Estate tab, and routing of the server's state to its panel. */
public final class LedgerClient {
    /** Adds the Estate tab. */
    public void register(HubTabs tabs) {
        tabs.register(
                new HubTab(
                        IncomeConstants.ESTATE_TAB,
                        "tab.equivalent_access.estate",
                        "equivalent_access:generator_deed",
                        IncomeConstants.ESTATE_TAB_ORDER,
                        host -> new EstatePanel()));
    }

    /** Gives a state from the server to the panel of the open Codex window, if any. */
    public void handle(LedgerStatePayload state) {
        if (Minecraft.getInstance().screen instanceof CodexHost host
                && host.panel(IncomeConstants.ESTATE_TAB) instanceof EstatePanel panel
                && panel.update(state)
                && host.shows(IncomeConstants.ESTATE_TAB)) {
            host.rebuild();
        }
    }
}
