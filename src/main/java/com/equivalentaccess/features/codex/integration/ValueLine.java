package com.equivalentaccess.features.codex.integration;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** One item's value in copper. */
public record ValueLine(String itemId, long value) {
    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ValueLine> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    ValueLine::itemId,
                    ByteBufCodecs.VAR_LONG,
                    ValueLine::value,
                    ValueLine::new);
}
