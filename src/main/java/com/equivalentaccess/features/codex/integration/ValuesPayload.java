package com.equivalentaccess.features.codex.integration;

import com.equivalentaccess.shared.platform.ModIds;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: every item value and the percentages, so that hovering can show prices. */
public record ValuesPayload(List<ValueLine> values, int buyPercent, int sellPercent)
        implements CustomPacketPayload {
    /** Keeps its own copy. */
    public ValuesPayload {
        values = List.copyOf(values);
    }

    /** The message's registry name. */
    public static final Type<ValuesPayload> TYPE = new Type<>(ModIds.id("values"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ValuesPayload> CODEC =
            StreamCodec.composite(
                    ValueLine.CODEC.apply(ByteBufCodecs.list()),
                    ValuesPayload::values,
                    ByteBufCodecs.VAR_INT,
                    ValuesPayload::buyPercent,
                    ByteBufCodecs.VAR_INT,
                    ValuesPayload::sellPercent,
                    ValuesPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
