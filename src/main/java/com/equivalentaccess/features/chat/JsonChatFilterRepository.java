package com.equivalentaccess.features.chat;

import com.equivalentaccess.shared.config.ConfigSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.google.gson.JsonObject;
import java.util.function.LongSupplier;

/** The filter of {@code chat_filters.json}. */
public final class JsonChatFilterRepository implements ChatFilterRepository {
    /** The filter file, read again when it changes. */
    private final ReloadingConfig<ChatFilterModel, ChatFilter> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonChatFilterRepository(ConfigSource<ChatFilterModel> source, LongSupplier clock) {
        this.config =
                new ReloadingConfig<>(
                        source,
                        ChatFilterModel::toEntity,
                        ChatFilterModel.fromJson(new JsonObject()).toEntity(),
                        clock);
    }

    /** The filter of the last good read. */
    @Override
    public ChatFilter get() {
        return config.get();
    }
}
