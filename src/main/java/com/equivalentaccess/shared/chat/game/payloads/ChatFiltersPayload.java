package com.equivalentaccess.shared.chat.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: the chat lines the datapacks hide. */
public record ChatFiltersPayload(List<String> hide) implements CustomPacketPayload {
    /** Keeps its own copy. */
    public ChatFiltersPayload {
        hide = List.copyOf(hide);
    }

    /** The message's registry name. */
    public static final Type<ChatFiltersPayload> TYPE =
            new Type<>(ModIdFormatter.id("chat_filters"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ChatFiltersPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
                    ChatFiltersPayload::hide,
                    ChatFiltersPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
