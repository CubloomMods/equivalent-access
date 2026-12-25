package com.equivalentaccess.features.income.integration;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** One generator as the Estate tab shows it. */
public record LedgerRow(String id, String name, String icon, long cost, long income, int owned) {
    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, LedgerRow> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    LedgerRow::id,
                    ByteBufCodecs.STRING_UTF8,
                    LedgerRow::name,
                    ByteBufCodecs.STRING_UTF8,
                    LedgerRow::icon,
                    ByteBufCodecs.VAR_LONG,
                    LedgerRow::cost,
                    ByteBufCodecs.VAR_LONG,
                    LedgerRow::income,
                    ByteBufCodecs.VAR_INT,
                    LedgerRow::owned,
                    LedgerRow::new);
}
