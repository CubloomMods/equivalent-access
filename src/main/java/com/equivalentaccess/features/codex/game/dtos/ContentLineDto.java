package com.equivalentaccess.features.codex.game.dtos;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** So many of an item inside something being sold, by the name its stacks show. */
public record ContentLineDto(Component name, int count) {
    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ContentLineDto> CODEC =
            StreamCodec.composite(
                    ComponentSerialization.TRUSTED_STREAM_CODEC,
                    ContentLineDto::name,
                    ByteBufCodecs.VAR_INT,
                    ContentLineDto::count,
                    ContentLineDto::new);
}
