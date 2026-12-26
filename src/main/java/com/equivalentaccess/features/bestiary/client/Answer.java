package com.equivalentaccess.features.bestiary.client;

import com.equivalentaccess.core.constants.BestiaryConstants;
import com.equivalentaccess.features.bestiary.integration.PurchasePayload;
import com.equivalentaccess.shared.codex.CodexHost;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** The band across a page that says how a purchase went, for a moment. */
final class Answer {
    private static final String KEY = "screen.equivalent_access.bestiary.";

    private Optional<Component> words = Optional.empty();
    private int left;

    void show(PurchasePayload answer) {
        words =
                Optional.of(
                        answer.count() > 0
                                ? Component.translatable(KEY + "bought", answer.count())
                                : Component.translatable(
                                        KEY
                                                + "refused."
                                                + answer.refusal().toLowerCase(Locale.ROOT)));
        left = BestiaryConstants.ANSWER_TICKS;
    }

    void tick() {
        if (left > 0 && --left == 0) clear();
    }

    void clear() {
        words = Optional.empty();
    }

    void render(CodexHost host, GuiGraphics g) {
        words.ifPresent(text -> {
            int y = host.top() + 150;
            g.pose().pushPose();
            g.pose().translate(0, 0, 200); // above the portrait and the drops
            g.fill(host.left() + 14, y, host.left() + 166, y + 13, host.theme().wax());
            JournalText.centred(host, g, text, 153, host.theme().paperRow());
            g.pose().popPose();
        });
    }
}
