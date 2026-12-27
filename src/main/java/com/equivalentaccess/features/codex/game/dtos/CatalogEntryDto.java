package com.equivalentaccess.features.codex.game.dtos;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** One learned item with what one of it costs and pays. */
public record CatalogEntryDto(String itemId, long buy, long sell) {
    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, CatalogEntryDto> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    CatalogEntryDto::itemId,
                    ByteBufCodecs.VAR_LONG,
                    CatalogEntryDto::buy,
                    ByteBufCodecs.VAR_LONG,
                    CatalogEntryDto::sell,
                    CatalogEntryDto::new);
}
