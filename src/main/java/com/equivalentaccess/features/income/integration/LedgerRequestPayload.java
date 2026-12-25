package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.shared.platform.ModIds;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: "send me my ledger". */
public record LedgerRequestPayload() implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<LedgerRequestPayload> TYPE = new Type<>(ModIds.id("ledger_request"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, LedgerRequestPayload> CODEC =
            StreamCodec.unit(new LedgerRequestPayload());

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
