package com.equivalentaccess.features.chat;

import com.equivalentaccess.core.constants.ChatConstants;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.equivalentaccess.shared.platform.ModPaths;
import java.util.List;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client only: cancels system chat lines that match the filter. Messages shown over the hotbar
 * (overlay) are left alone.
 */
final class ChatClient {
    private static final ChatFilterRepository FILTER =
            new JsonChatFilterRepository(
                    new ReloadingConfig<>(
                            new JsonFileSource<>(
                                    ModPaths.config("chat_filters.json"),
                                    ChatConstants.SAMPLE,
                                    ChatFilterModel::fromJson),
                            ChatFilterModel::toEntity,
                            ChatFilterModel.fromJson(new com.google.gson.JsonObject()).toEntity(),
                            System::currentTimeMillis));
    private static List<String> reported = List.of();

    private ChatClient() {}

    static void register() {
        NeoForge.EVENT_BUS.addListener(
                ClientChatReceivedEvent.System.class,
                event -> {
                    if (event.isOverlay()) return;
                    ChatFilter filter = FILTER.get();
                    report(filter);
                    if (filter.hides(event.getMessage().getString())) event.setCanceled(true);
                });
    }

    private static void report(ChatFilter filter) {
        if (!filter.rejected().equals(reported)) {
            reported = filter.rejected();
            if (!reported.isEmpty())
                ModConstants.LOG.warn(
                        "chat_filters.json: not valid regular expressions, skipped: {}", reported);
        }
    }
}
