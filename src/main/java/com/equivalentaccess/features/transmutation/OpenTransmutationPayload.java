package com.equivalentaccess.features.transmutation;

import com.equivalentaccess.EquivalentAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: "please open my Transmutation screen". */
public record OpenTransmutationPayload() implements CustomPacketPayload {
    public static final Type<OpenTransmutationPayload> TYPE =
            new Type<>(EquivalentAccess.id("open_transmutation"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenTransmutationPayload> CODEC =
            StreamCodec.unit(new OpenTransmutationPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
