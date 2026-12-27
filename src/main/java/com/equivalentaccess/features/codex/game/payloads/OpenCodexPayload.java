package com.equivalentaccess.features.codex.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: the player asks for the Codex. */
public record OpenCodexPayload() implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<OpenCodexPayload> TYPE = new Type<>(ModIdFormatter.id("open_codex"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenCodexPayload> CODEC =
            StreamCodec.unit(new OpenCodexPayload());

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
