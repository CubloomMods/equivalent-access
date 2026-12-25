package com.equivalentaccess.features.chat;

import com.equivalentaccess.shared.config.ReloadingConfig;

/** The filter of {@code chat_filters.json}. */
public final class JsonChatFilterRepository implements ChatFilterRepository {
    private final ReloadingConfig<ChatFilterModel, ChatFilter> config;

    /** Serves what {@code config} holds. */
    public JsonChatFilterRepository(ReloadingConfig<ChatFilterModel, ChatFilter> config) {
        this.config = config;
    }

    /** The filter of the last good read. */
    @Override
    public ChatFilter get() {
        return config.get();
    }
}
