package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.shared.platform.ModIds;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: "buy one of this generator". */
public record LedgerBuyPayload(String generatorId) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<LedgerBuyPayload> TYPE = new Type<>(ModIds.id("ledger_buy"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, LedgerBuyPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    LedgerBuyPayload::generatorId,
                    LedgerBuyPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
