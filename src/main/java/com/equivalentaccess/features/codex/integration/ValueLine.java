package com.equivalentaccess.features.codex.integration;

import com.equivalentaccess.features.economy.money.domain.Copper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** One item's value in copper, which may be a fraction. */
public record ValueLine(String itemId, Copper value) {
    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ValueLine> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    ValueLine::itemId,
                    ByteBufCodecs.STRING_UTF8.map(Copper::parse, Copper::toString),
                    ValueLine::value,
                    ValueLine::new);
}
