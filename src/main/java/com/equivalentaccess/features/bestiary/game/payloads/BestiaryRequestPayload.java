package com.equivalentaccess.features.bestiary.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: tell me the Bestiary. */
public record BestiaryRequestPayload() implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<BestiaryRequestPayload> TYPE =
            new Type<>(ModIdFormatter.id("bestiary_request"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, BestiaryRequestPayload> CODEC =
            StreamCodec.unit(new BestiaryRequestPayload());

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
