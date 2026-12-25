package com.equivalentaccess.features.codex.integration;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** So many of an item inside something being sold. */
public record ContentLine(String itemId, int count) {
    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ContentLine> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    ContentLine::itemId,
                    ByteBufCodecs.VAR_INT,
                    ContentLine::count,
                    ContentLine::new);
}
