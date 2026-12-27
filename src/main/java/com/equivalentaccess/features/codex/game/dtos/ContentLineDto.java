package com.equivalentaccess.features.codex.game.dtos;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** So many of an item inside something being sold. */
public record ContentLineDto(String itemId, int count) {
    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ContentLineDto> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    ContentLineDto::itemId,
                    ByteBufCodecs.VAR_INT,
                    ContentLineDto::count,
                    ContentLineDto::new);
}
