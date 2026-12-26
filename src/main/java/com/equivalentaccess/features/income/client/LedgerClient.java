package com.equivalentaccess.features.income.client;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.integration.LedgerStatePayload;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.HubTab;
import com.equivalentaccess.shared.codex.HubTabs;
import net.minecraft.client.Minecraft;

/** The Estate tab, and routing of the server's state to its panel. */
public final class LedgerClient {
    /** Whether the pack has any generator, as the server last said. */
    private boolean offered;

    /** Adds the Estate tab, which shows once the server has named a generator. */
    public void register(HubTabs tabs) {
        tabs.register(
                new HubTab(
                        IncomeConstants.ESTATE_TAB,
                        "tab.equivalent_access.estate",
                        "equivalent_access:generator_deed",
                        IncomeConstants.ESTATE_TAB_ORDER,
                        host -> new EstatePanel(),
                        () -> offered));
    }

    /** Takes a state from the server: whether to offer the tab, and what its panel shows. */
    public void handle(LedgerStatePayload state) {
        boolean offeredBefore = offered;
        offered = !state.rows().isEmpty();
        if (Minecraft.getInstance().screen instanceof CodexHost host
                && host.panel(IncomeConstants.ESTATE_TAB) instanceof EstatePanel panel) {
            boolean changed = panel.update(state) && host.shows(IncomeConstants.ESTATE_TAB);
            if (changed || offered != offeredBefore) host.rebuild();
        }
    }
}
