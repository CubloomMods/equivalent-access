package com.equivalentaccess.features.codex.integration;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** One learned item with what one of it costs and pays. */
public record CatalogEntry(String itemId, long buy, long sell) {
    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, CatalogEntry> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    CatalogEntry::itemId,
                    ByteBufCodecs.VAR_LONG,
                    CatalogEntry::buy,
                    ByteBufCodecs.VAR_LONG,
                    CatalogEntry::sell,
                    CatalogEntry::new);
}
