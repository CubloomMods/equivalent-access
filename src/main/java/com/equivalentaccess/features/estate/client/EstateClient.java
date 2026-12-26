package com.equivalentaccess.features.estate.client;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.domain.entities.HubTabEntity;
import com.equivalentaccess.features.codex.domain.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.domain.services.ClientFeedbackService;
import com.equivalentaccess.features.estate.domain.EstateView;
import com.equivalentaccess.features.estate.integration.EstateFullPayload;
import com.equivalentaccess.features.estate.integration.EstateStatePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

/** The Estate tab, and routing of the server's state to its panel. */
public final class EstateClient {
    /** Whether the pack has any holding, as the server last said. */
    private boolean offered;

    /** How many holdings are full, as the server last said. */
    private int full;

    /** Sounds, and whether notices are wanted. */
    private final ClientFeedbackService feedback;

    /** The animations, kept while the window is closed. */
    private final EstateEffects effects;

    /** Animations sound through {@code feedback}. */
    public EstateClient(ClientFeedbackService feedback) {
        this.effects = new EstateEffects(feedback);
        this.feedback = feedback;
    }

    /** Adds the Estate tab, which shows once the server has named a holding. */
    public void register(HubTabsRegistry tabs) {
        tabs.register(
                new HubTabEntity(
                        Constants.Income.ESTATE_TAB,
                        "tab.equivalent_access.estate",
                        "equivalent_access:holding_deed",
                        Constants.Income.ESTATE_TAB_ORDER,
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
        if (Minecraft.getInstance().screen instanceof CodexHostScreen host
                && host.panel(Constants.Income.ESTATE_TAB) instanceof EstatePanel panel) {
            panel.update(state);
            if (offered != offeredBefore) host.rebuild();
        }
    }

    /** Shows and sounds that holdings filled, unless the player turned notices off. */
    public void handle(EstateFullPayload filled) {
        if (!feedback.notices()) return;
        Component words =
                filled.names().size() == 1
                        ? EstateDraw.words("notice_one", filled.names().get(0))
                        : EstateDraw.words("notice_many", filled.names().size());
        SystemToast.add(
                Minecraft.getInstance().getToasts(),
                SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                EstateDraw.words("title"),
                words);
        feedback.play(Constants.Income.FULL_SOUND);
    }
}
