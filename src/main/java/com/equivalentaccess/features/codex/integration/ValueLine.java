package com.equivalentaccess.features.codex.integration;

import com.equivalentaccess.features.economy.money.domain.entities.CopperEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** One item's value in copper, which may be a fraction. */
public record ValueLine(String itemId, CopperEntity value) {
    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ValueLine> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    ValueLine::itemId,
                    ByteBufCodecs.STRING_UTF8.map(CopperEntity::parse, CopperEntity::toString),
                    ValueLine::value,
                    ValueLine::new);
}
