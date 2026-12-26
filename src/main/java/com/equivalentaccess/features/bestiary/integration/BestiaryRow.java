package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.features.bestiary.domain.JournalRow;
import com.equivalentaccess.features.bestiary.domain.Progress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** How a {@link JournalRow} goes over the network. */
final class BestiaryRow {
    static final StreamCodec<RegistryFriendlyByteBuf, JournalRow> CODEC =
            StreamCodec.of(BestiaryRow::write, BestiaryRow::read);

    private BestiaryRow() {}

    private static void write(RegistryFriendlyByteBuf buffer, JournalRow row) {
        buffer.writeUtf(row.id());
        buffer.writeVarInt(row.progress().defeated());
        buffer.writeVarInt(row.progress().fromSigils());
        buffer.writeVarInt(row.needed());
        buffer.writeBoolean(row.sigil());
        buffer.writeCollection(row.drops(), (out, id) -> out.writeUtf(id));
        buffer.writeDouble(row.portraitScale());
    }

    private static JournalRow read(RegistryFriendlyByteBuf buffer) {
        return new JournalRow(
                buffer.readUtf(),
                new Progress(buffer.readVarInt(), buffer.readVarInt()),
                buffer.readVarInt(),
                buffer.readBoolean(),
                buffer.readList(in -> in.readUtf()),
                buffer.readDouble());
    }
}
