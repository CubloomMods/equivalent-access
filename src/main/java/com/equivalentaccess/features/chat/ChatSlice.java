package com.equivalentaccess.features.chat;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.ChatConstants;
import com.equivalentaccess.shared.codex.HubTabs;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.equivalentaccess.shared.platform.ModPaths;
import com.google.gson.JsonObject;
import net.neoforged.bus.api.IEventBus;

/** A client-side filter that hides chat lines the pack does not want. */
public final class ChatSlice implements FeatureSlice {
    @Override
    public String name() {
        return "chat";
    }

    @Override
    public void registerCommon(IEventBus modBus) {}

    @Override
    public void registerClient(IEventBus modBus, HubTabs tabs) {
        ChatFilterRepository filters =
                new JsonChatFilterRepository(
                        new ReloadingConfig<>(
                                new JsonFileSource<>(
                                        ModPaths.config("chat_filters.json"),
                                        ChatConstants.SAMPLE,
                                        ChatFilterModel::fromJson),
                                ChatFilterModel::toEntity,
                                ChatFilterModel.fromJson(new JsonObject()).toEntity(),
                                System::currentTimeMillis));
        new ChatClient(filters).register();
    }
}
