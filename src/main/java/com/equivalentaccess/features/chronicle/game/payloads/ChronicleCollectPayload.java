package com.equivalentaccess.features.chronicle.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** The client asks to collect one story's store, or with no id all of them. */
public record ChronicleCollectPayload(Optional<String> storyId) implements CustomPacketPayload {
    /** The message id. */
    public static final Type<ChronicleCollectPayload> TYPE =
            new Type<>(ModIdFormatter.id("chronicle_collect"));

    /** How it travels. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ChronicleCollectPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8),
                    ChronicleCollectPayload::storyId,
                    ChronicleCollectPayload::new);

    /** The message id. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
