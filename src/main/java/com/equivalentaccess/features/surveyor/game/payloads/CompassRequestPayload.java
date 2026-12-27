package com.equivalentaccess.features.surveyor.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: "what compasses are there?". */
public record CompassRequestPayload() implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<CompassRequestPayload> TYPE =
            new Type<>(ModIdFormatter.id("compass_request"));

    /** It carries nothing. */
    public static final StreamCodec<RegistryFriendlyByteBuf, CompassRequestPayload> CODEC =
            StreamCodec.unit(new CompassRequestPayload());

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
