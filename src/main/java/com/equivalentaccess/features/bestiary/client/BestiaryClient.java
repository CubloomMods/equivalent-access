package com.equivalentaccess.features.bestiary.client;

import com.equivalentaccess.core.constants.BestiaryConstants;
import com.equivalentaccess.features.bestiary.integration.BestiaryStatePayload;
import com.equivalentaccess.features.bestiary.integration.PurchasePayload;
import com.equivalentaccess.shared.codex.ClientFeedback;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.HubTab;
import com.equivalentaccess.shared.codex.HubTabs;
import net.minecraft.client.Minecraft;

/** The Bestiary tab, and routing of the server's state to its panel. */
public final class BestiaryClient {
    private final ClientFeedback feedback;

    /** Sounds and notices go through {@code feedback}. */
    public BestiaryClient(ClientFeedback feedback) {
        this.feedback = feedback;
    }

    /** Sounds the answer to a purchase and writes it on the open page. */
    public void handle(PurchasePayload answer) {
        feedback.play(
                answer.count() > 0 ? BestiaryConstants.BUY_SOUND : BestiaryConstants.REFUSED_SOUND);
        if (Minecraft.getInstance().screen instanceof CodexHost host
                && host.panel(BestiaryConstants.TAB) instanceof BestiaryPanel panel) {
            panel.answer(answer);
        }
    }

    /** Adds the tab. */
    public void register(HubTabs tabs) {
        tabs.register(
                new HubTab(
                        BestiaryConstants.TAB,
                        "tab.equivalent_access.bestiary",
                        "minecraft:skeleton_skull",
                        BestiaryConstants.TAB_ORDER,
                        host -> new BestiaryPanel()));
    }

    /** Gives a state from the server to the panel of the open Codex window, if any. */
    public void handle(BestiaryStatePayload state) {
        if (Minecraft.getInstance().screen instanceof CodexHost host
                && host.panel(BestiaryConstants.TAB) instanceof BestiaryPanel panel) {
            panel.update(state);
        }
    }
}
