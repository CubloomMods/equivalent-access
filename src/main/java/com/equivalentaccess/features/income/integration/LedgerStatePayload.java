package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.shared.platform.ModIds;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: everything the Estate tab shows. */
public record LedgerStatePayload(
        List<LedgerRow> rows, long ratePerMinute, long earned, long waiting)
        implements CustomPacketPayload {
    /** Keeps its own copies of what it is given. */
    public LedgerStatePayload {
        rows = List.copyOf(rows);
    }

    /** The message's registry name. */
    public static final Type<LedgerStatePayload> TYPE = new Type<>(ModIds.id("ledger_state"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, LedgerStatePayload> CODEC =
            StreamCodec.composite(
                    LedgerRow.CODEC.apply(ByteBufCodecs.list()),
                    LedgerStatePayload::rows,
                    ByteBufCodecs.VAR_LONG,
                    LedgerStatePayload::ratePerMinute,
                    ByteBufCodecs.VAR_LONG,
                    LedgerStatePayload::earned,
                    ByteBufCodecs.VAR_LONG,
                    LedgerStatePayload::waiting,
                    LedgerStatePayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
