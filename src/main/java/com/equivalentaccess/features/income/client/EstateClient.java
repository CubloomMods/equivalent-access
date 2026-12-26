package com.equivalentaccess.features.income.client;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.domain.EstateView;
import com.equivalentaccess.features.income.integration.EstateStatePayload;
import com.equivalentaccess.shared.codex.ClientFeedback;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.HubTab;
import com.equivalentaccess.shared.codex.HubTabs;
import net.minecraft.client.Minecraft;

/** The Estate tab, and routing of the server's state to its panel. */
public final class EstateClient {
    /** Whether the pack has any holding, as the server last said. */
    private boolean offered;

    /** How many holdings are full, as the server last said. */
    private int full;

    /** The animations, kept while the window is closed. */
    private final EstateEffects effects;

    /** Animations sound through {@code feedback}. */
    public EstateClient(ClientFeedback feedback) {
        this.effects = new EstateEffects(feedback);
    }

    /** Adds the Estate tab, which shows once the server has named a holding. */
    public void register(HubTabs tabs) {
        tabs.register(
                new HubTab(
                        IncomeConstants.ESTATE_TAB,
                        "tab.equivalent_access.estate",
                        "equivalent_access:holding_deed",
                        IncomeConstants.ESTATE_TAB_ORDER,
                        host -> new EstatePanel(effects),
                        () -> offered,
                        () -> full));
    }

    /** Takes a state from the server: whether to offer the tab, and what its panel shows. */
    public void handle(EstateStatePayload state) {
        boolean offeredBefore = offered;
        offered = !state.rows().isEmpty();
        full =
                (int)
                        state.rows().stream()
                                .filter(r -> EstateView.full(r.stored(), r.capacity()))
                                .count();
        if (Minecraft.getInstance().screen instanceof CodexHost host
                && host.panel(IncomeConstants.ESTATE_TAB) instanceof EstatePanel panel) {
            panel.update(state);
            if (offered != offeredBefore) host.rebuild();
        }
    }
}
