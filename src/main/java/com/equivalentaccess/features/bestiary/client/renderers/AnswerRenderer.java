package com.equivalentaccess.features.bestiary.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.game.payloads.PurchasePayload;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** The band across a page that says how a purchase went, for a moment. */
public final class AnswerRenderer {
    /** The start of every text key of the page. */
    private static final String KEY = "screen.equivalent_access.bestiary.";

    /** What is shown; empty when there is nothing to say. */
    private Optional<Component> words = Optional.empty();

    /** Client ticks before the words go away. */
    private int left;

    /** Shows how a purchase went, for a few seconds. */
    public void show(PurchasePayload answer) {
        words =
                Optional.of(
                        answer.count() > 0
                                ? Component.translatable(KEY + "bought", answer.count())
                                : Component.translatable(
                                        KEY
                                                + "refused."
                                                + answer.refusal().toLowerCase(Locale.ROOT)));
        left = Constants.Bestiary.ANSWER_TICKS;
    }

    /** Counts down, and clears when the time is up. */
    public void tick() {
        if (left > 0 && --left == 0) clear();
    }

    /** Removes the words at once. */
    public void clear() {
        words = Optional.empty();
    }

    /** Draws the strip over the page, when there is something to say. */
    public void render(CodexHostScreen host, GuiGraphics g) {
        words.ifPresent(text -> {
            int y = host.top() + 150;
            g.pose().pushPose();
            g.pose().translate(0, 0, 200); // above the portrait and the drops
            g.fill(host.left() + 14, y, host.left() + 166, y + 13, host.theme().wax());
            JournalTextRenderer.centred(host, g, text, 153, host.theme().paperRow());
            g.pose().popPose();
        });
    }
}
