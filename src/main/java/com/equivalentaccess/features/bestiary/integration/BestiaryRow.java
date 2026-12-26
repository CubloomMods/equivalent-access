package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.domain.DropLine;
import com.equivalentaccess.features.bestiary.domain.JournalRow;
import com.equivalentaccess.features.bestiary.domain.Progress;
import java.util.Optional;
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
        buffer.writeVarLong(row.price());
        buffer.writeCollection(
                row.drops(),
                (out, line) -> {
                    out.writeUtf(line.item().orElse(""));
                    out.writeEnum(line.rarity());
                });
        buffer.writeDouble(row.portraitScale());
        buffer.writeBoolean(row.favourite());
    }

    private static JournalRow read(RegistryFriendlyByteBuf buffer) {
        return new JournalRow(
                buffer.readUtf(),
                new Progress(buffer.readVarInt(), buffer.readVarInt()),
                buffer.readVarInt(),
                buffer.readBoolean(),
                buffer.readVarLong(),
                buffer.readList(in ->
                        new DropLine(
                                Optional.of(in.readUtf()).filter(id -> !id.isEmpty()),
                                in.readEnum(Enums.DropRarity.class))),
                buffer.readDouble(),
                buffer.readBoolean());
    }
}
