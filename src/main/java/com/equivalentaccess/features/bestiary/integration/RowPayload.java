package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.features.bestiary.domain.JournalRow;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: one line of the journal changed. */
public record RowPayload(JournalRow row) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<RowPayload> TYPE = new Type<>(ModIdFormatter.id("bestiary_row"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, RowPayload> CODEC =
            BestiaryRow.CODEC.map(RowPayload::new, RowPayload::row);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
