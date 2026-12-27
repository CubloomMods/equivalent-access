package com.equivalentaccess.features.codex.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: why a trade did not happen, to be shown inside the Codex. */
public record NoticePayload(Component message) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<NoticePayload> TYPE = new Type<>(ModIdFormatter.id("notice"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, NoticePayload> CODEC =
            StreamCodec.composite(
                    ComponentSerialization.STREAM_CODEC,
                    NoticePayload::message,
                    NoticePayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
