package com.equivalentaccess.features.bestiary.client.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.client.formatters.CreatureNameFormatter;
import com.equivalentaccess.features.bestiary.client.screens.BestiaryScreen;
import com.equivalentaccess.features.bestiary.game.payloads.BestiaryOfferedPayload;
import com.equivalentaccess.features.bestiary.game.payloads.BestiaryStatePayload;
import com.equivalentaccess.features.bestiary.game.payloads.FavouritePayload;
import com.equivalentaccess.features.bestiary.game.payloads.MilestonePayload;
import com.equivalentaccess.features.bestiary.game.payloads.PurchasePayload;
import com.equivalentaccess.features.bestiary.game.payloads.RowPayload;
import com.equivalentaccess.features.bestiary.game.payloads.UnlockedPayload;
import com.equivalentaccess.features.codex.client.entities.HubTabEntity;
import com.equivalentaccess.features.codex.client.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.domain.services.ClientFeedbackService;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** The Bestiary tab, and routing of the server's state to its panel. */
public final class BestiaryTabHandler {
    /** Plays the Bestiary's sounds and says whether notices are wanted. */
    private final ClientFeedbackService feedback;

    /** Whether the server's pack has the page; not until it says so. */
    private boolean offered;

    /** Sounds and notices go through {@code feedback}. */
    public BestiaryTabHandler(ClientFeedbackService feedback) {
        this.feedback = feedback;
    }

    /** Shows and sounds that a sigil unlocked, unless the player turned notices off. */
    public void handle(UnlockedPayload unlocked) {
        if (!feedback.notices()) return;
        notice(
                Component.translatable("toast.equivalent_access.unlocked"),
                Component.literal(CreatureNameFormatter.of(unlocked.entityId())));
        feedback.play(Constants.Bestiary.UNLOCK_SOUND);
    }

    /** Shows and sounds a milestone, unless the player turned notices off. */
    public void handle(MilestonePayload reached) {
        if (!feedback.notices()) return;
        MutableComponent words = Component.literal(CreatureNameFormatter.of(reached.entityId()));
        if (reached.discount() > 0) {
            words.append(
                    Component.translatable("toast.equivalent_access.discount", reached.discount()));
        }
        if (reached.coins() > 0) {
            words.append(" +").append(CoinLabelsFormatter.component(reached.coins()));
        }
        notice(Component.translatableWithFallback(reached.name(), reached.name()), words);
        feedback.play(
                reached.sound().isEmpty() ? Constants.Bestiary.MILESTONE_SOUND : reached.sound());
    }

    /** Puts a toast in the corner, replacing the one before it. */
    private static void notice(Component title, Component words) {
        SystemToast.add(
                Minecraft.getInstance().getToasts(),
                SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                title,
                words);
    }

    /** Sounds the answer to a purchase and writes it on the open page. */
    public void handle(PurchasePayload answer) {
        feedback.play(
                answer.count() > 0
                        ? Constants.Bestiary.BUY_SOUND
                        : Constants.Bestiary.REFUSED_SOUND);
        if (Minecraft.getInstance().screen instanceof CodexHostScreen host
                && host.panel(Constants.Bestiary.TAB) instanceof BestiaryScreen panel) {
            panel.answer(answer);
        }
    }

    /** Adds the tab. */
    public void register(HubTabsRegistry tabs) {
        tabs.register(
                new HubTabEntity(
                        Constants.Bestiary.TAB,
                        "tab.equivalent_access.bestiary",
                        "minecraft:skeleton_skull",
                        Constants.Bestiary.TAB_ORDER,
                        host -> new BestiaryScreen(),
                        this::offered));
    }

    /** Whether the page is there, for its tab and for those who want faces. */
    public boolean offered() {
        return offered;
    }

    /** Shows or hides the tab when the pack's choice changes. */
    public void handle(BestiaryOfferedPayload payload) {
        if (offered == payload.offered()) return;
        offered = payload.offered();
        if (Minecraft.getInstance().screen instanceof CodexHostScreen host) host.rebuild();
    }

    /** Shows a pin on the open window at once. */
    public void handle(FavouritePayload favourite) {
        if (Minecraft.getInstance().screen instanceof CodexHostScreen host
                && host.panel(Constants.Bestiary.TAB) instanceof BestiaryScreen panel) {
            panel.pinned(favourite);
        }
    }

    /** Brings one line of the open window up to date. */
    public void handle(RowPayload changed) {
        if (Minecraft.getInstance().screen instanceof CodexHostScreen host
                && host.panel(Constants.Bestiary.TAB) instanceof BestiaryScreen panel) {
            panel.update(changed);
        }
    }

    /** Gives a state from the server to the panel of the open Codex window, if any. */
    public void handle(BestiaryStatePayload state) {
        if (Minecraft.getInstance().screen instanceof CodexHostScreen host
                && host.panel(Constants.Bestiary.TAB) instanceof BestiaryScreen panel) {
            panel.update(state);
        }
    }
}
