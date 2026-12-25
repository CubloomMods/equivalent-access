package com.equivalentaccess.features.chat;

import com.equivalentaccess.app.FeatureSlice;
import net.neoforged.bus.api.IEventBus;

/** Slice: a client-side filter that hides chat lines the pack does not want (see ChatFilter). */
public final class ChatSlice implements FeatureSlice {
    @Override
    public String name() {
        return "chat";
    }

    @Override
    public void registerCommon(IEventBus modBus) {}

    @Override
    public void registerClient(IEventBus modBus) {
        ChatClient.register();
    }
}
