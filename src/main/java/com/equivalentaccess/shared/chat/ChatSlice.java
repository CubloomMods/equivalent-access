package com.equivalentaccess.shared.chat;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.chat.client.handlers.ChatClientHandler;
import com.equivalentaccess.shared.chat.data.models.ChatFilterModel;
import com.equivalentaccess.shared.chat.data.repositories.JsonChatFilterRepository;
import com.equivalentaccess.shared.chat.domain.repositories.ChatFilterRepository;
import com.equivalentaccess.shared.config.datasources.JsonFileDataSource;
import com.equivalentaccess.shared.platform.calculators.ModPathCalculator;
import net.neoforged.bus.api.IEventBus;

/** A client-side filter that hides chat lines the pack does not want. */
public final class ChatSlice implements FeatureSlice {
    /** Returns "chat". */
    @Override
    public String name() {
        return "chat";
    }

    /** Nothing: the filter is client-only. */
    @Override
    public void registerCommon(IEventBus modBus) {}

    /** Loads the filter and listens to the chat. */
    @Override
    public void registerClient(IEventBus modBus) {
        ChatFilterRepository filters =
                new JsonChatFilterRepository(
                        new JsonFileDataSource<>(
                                ModPathCalculator.config("chat_filters.json"),
                                Constants.Chat.SAMPLE,
                                ChatFilterModel::fromJson),
                        () -> System.nanoTime() / 1_000_000);
        new ChatClientHandler(filters).register();
    }
}
