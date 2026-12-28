package com.equivalentaccess.shared.chat.client.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.chat.client.states.SentChatFiltersState;
import com.equivalentaccess.shared.chat.domain.repositories.ChatFilterRepository;
import com.equivalentaccess.shared.chat.domain.services.ChatFilterService;
import java.util.List;
import net.neoforged.neoforge.common.NeoForge;

/** Cancels system chat lines the filter hides. Messages over the hotbar are left alone. */
public final class ChatClientHandler {
    /** The pack's chat filters. */
    private final ChatFilterRepository filters;

    /** The server's datapack filters. */
    private final SentChatFiltersState sent;

    /** The bad patterns already warned of. */
    private List<String> reported = List.of();

    /** Hides what the filter of {@code filters} or of {@code sent} hides. */
    public ChatClientHandler(ChatFilterRepository filters, SentChatFiltersState sent) {
        this.filters = filters;
        this.sent = sent;
    }

    /** Listens for system chat lines. */
    public void register() {
        NeoForge.EVENT_BUS.addListener(
                net.neoforged.neoforge.client.event.ClientChatReceivedEvent.System.class,
                this::onChat);
    }

    /** Hides a system line that matches a pattern. */
    private void onChat(net.neoforged.neoforge.client.event.ClientChatReceivedEvent.System event) {
        if (event.isOverlay()) return;
        ChatFilterService filter = filters.get();
        report(filter);
        String line = event.getMessage().getString();
        if (filter.hides(line) || sent.filter().hides(line)) event.setCanceled(true);
    }

    /** Warns of bad patterns once each time they change. */
    private void report(ChatFilterService filter) {
        if (filter.rejected().equals(reported)) return;
        reported = filter.rejected();
        if (!reported.isEmpty()) {
            Constants.Mod.LOG.warn(
                    "chat_filters.json: not valid regular expressions, skipped: {}", reported);
        }
    }
}
