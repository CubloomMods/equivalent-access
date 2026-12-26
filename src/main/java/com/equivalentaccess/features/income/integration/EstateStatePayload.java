package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.shared.platform.ModIds;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: everything the Estate tab shows. */
public record EstateStatePayload(
        List<EstateRow> rows, long ratePerMinute, long earned, long waiting)
        implements CustomPacketPayload {
    /** Keeps its own copies of what it is given. */
    public EstateStatePayload {
        rows = List.copyOf(rows);
    }

    /** The message's registry name. */
    public static final Type<EstateStatePayload> TYPE = new Type<>(ModIds.id("estate_state"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, EstateStatePayload> CODEC =
            StreamCodec.composite(
                    EstateRow.CODEC.apply(ByteBufCodecs.list()),
                    EstateStatePayload::rows,
                    ByteBufCodecs.VAR_LONG,
                    EstateStatePayload::ratePerMinute,
                    ByteBufCodecs.VAR_LONG,
                    EstateStatePayload::earned,
                    ByteBufCodecs.VAR_LONG,
                    EstateStatePayload::waiting,
                    EstateStatePayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
