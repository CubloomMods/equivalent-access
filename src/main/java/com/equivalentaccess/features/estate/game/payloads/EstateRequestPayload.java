package com.equivalentaccess.features.estate.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: "send me my estate". */
public record EstateRequestPayload() implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<EstateRequestPayload> TYPE =
            new Type<>(ModIdFormatter.id("estate_request"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, EstateRequestPayload> CODEC =
            StreamCodec.unit(new EstateRequestPayload());

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
