package com.equivalentaccess.features.chronicle.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: "send me my chronicle". */
public record ChronicleRequestPayload() implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<ChronicleRequestPayload> TYPE =
            new Type<>(ModIdFormatter.id("chronicle_request"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ChronicleRequestPayload> CODEC =
            StreamCodec.unit(new ChronicleRequestPayload());

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
