package com.equivalentaccess.features.estate.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** The client asks to collect one holding's store, or with no id all of them. */
public record EstateCollectPayload(Optional<String> holdingId) implements CustomPacketPayload {
    /** The message id. */
    public static final Type<EstateCollectPayload> TYPE =
            new Type<>(ModIdFormatter.id("estate_collect"));

    /** How it travels. */
    public static final StreamCodec<RegistryFriendlyByteBuf, EstateCollectPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8),
                    EstateCollectPayload::holdingId,
                    EstateCollectPayload::new);

    /** The message id. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
