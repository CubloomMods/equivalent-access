package com.equivalentaccess.features.chronicle.client.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.chronicle.client.renderers.ChronicleDrawRenderer;
import com.equivalentaccess.features.chronicle.client.renderers.ChronicleEffectsRenderer;
import com.equivalentaccess.features.chronicle.client.screens.ChronicleScreen;
import com.equivalentaccess.features.chronicle.domain.calculators.ChronicleViewCalculator;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleFullPayload;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleStatePayload;
import com.equivalentaccess.features.codex.client.entities.HubTabEntity;
import com.equivalentaccess.features.codex.client.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.domain.services.ClientFeedbackService;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

/** The Chronicle tab, and routing of the server's state to its panel. */
public final class ChronicleTabHandler {
    /** Whether the pack has any story, as the server last said. */
    private boolean offered;

    /** How many stories are full, as the server last said. */
    private int full;

    /** Sounds, and whether notices are wanted. */
    private final ClientFeedbackService feedback;

    /** The animations, kept while the window is closed. */
    private final ChronicleEffectsRenderer effects;

    /** Animations sound through {@code feedback}. */
    public ChronicleTabHandler(ClientFeedbackService feedback) {
        this.effects = new ChronicleEffectsRenderer(feedback);
        this.feedback = feedback;
    }

    /** Adds the Chronicle tab, which shows once the server has named a story. */
    public void register(HubTabsRegistry tabs) {
        tabs.register(
                new HubTabEntity(
                        Constants.Income.CHRONICLE_TAB,
                        "tab.equivalent_access.chronicle",
                        "equivalent_access:keepsake",
                        Constants.Income.CHRONICLE_TAB_ORDER,
                        host -> new ChronicleScreen(effects),
                        () -> offered,
                        () -> full));
    }

    /** Takes a state from the server: whether to offer the tab, and what its panel shows. */
    public void handle(ChronicleStatePayload state) {
        boolean offeredBefore = offered;
        offered = !state.rows().isEmpty();
        full =
                (int)
                        state.rows().stream()
                                .filter(r -> ChronicleViewCalculator.full(r.stored(), r.capacity()))
                                .count();
        if (Minecraft.getInstance().screen instanceof CodexHostScreen host
                && host.panel(Constants.Income.CHRONICLE_TAB) instanceof ChronicleScreen panel) {
            panel.update(state);
            if (offered != offeredBefore) host.rebuild();
        }
    }

    /** Shows and sounds that stories filled, unless the player turned notices off. */
    public void handle(ChronicleFullPayload filled) {
        if (!feedback.notices()) return;
        Component words =
                filled.names().size() == 1
                        ? ChronicleDrawRenderer.words("notice_one", filled.names().get(0))
                        : ChronicleDrawRenderer.words("notice_many", filled.names().size());
        SystemToast.add(
                Minecraft.getInstance().getToasts(),
                SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                ChronicleDrawRenderer.words("title"),
                words);
        feedback.play(Constants.Income.FULL_SOUND);
    }
}
