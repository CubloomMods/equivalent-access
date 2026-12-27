package com.equivalentaccess.shared.chat.data.repositories;

import com.equivalentaccess.shared.chat.data.models.ChatFilterModel;
import com.equivalentaccess.shared.chat.domain.repositories.ChatFilterRepository;
import com.equivalentaccess.shared.chat.domain.services.ChatFilterService;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.google.gson.JsonObject;
import java.util.function.LongSupplier;

/** The filter of {@code chat_filters.json}. */
public final class JsonChatFilterRepository implements ChatFilterRepository {
    /** The filter file, read again when it changes. */
    private final ReloadingConfigCache<ChatFilterModel, ChatFilterService> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonChatFilterRepository(ConfigDataSource<ChatFilterModel> source, LongSupplier clock) {
        this.config =
                new ReloadingConfigCache<>(
                        source,
                        ChatFilterModel::toEntity,
                        ChatFilterModel.fromJson(new JsonObject()).toEntity(),
                        clock);
    }

    /** The filter of the last good read. */
    @Override
    public ChatFilterService get() {
        return config.get();
    }
}
