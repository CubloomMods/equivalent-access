package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.domain.DropLine;
import com.equivalentaccess.features.bestiary.domain.JournalRow;
import com.equivalentaccess.features.bestiary.domain.Progress;
import com.equivalentaccess.features.bestiary.domain.Standing;
import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** How a {@link JournalRow} goes over the network. */
final class BestiaryRow {
    /** How one journal line travels to a client. */
    static final StreamCodec<RegistryFriendlyByteBuf, JournalRow> CODEC =
            StreamCodec.of(BestiaryRow::write, BestiaryRow::read);

    /** Holds functions only: never made. */
    private BestiaryRow() {}

    /** Writes a line. */
    private static void write(RegistryFriendlyByteBuf buffer, JournalRow row) {
        buffer.writeUtf(row.id());
        buffer.writeVarInt(row.progress().defeated());
        buffer.writeVarInt(row.progress().fromSigils());
        buffer.writeVarInt(row.needed());
        buffer.writeBoolean(row.sigil());
        buffer.writeVarLong(row.price());
        buffer.writeCollection(row.drops(), (out, line) -> writeLine(out, line));
        buffer.writeDouble(row.portraitScale());
        buffer.writeBoolean(row.favourite());
        Standing standing = row.standing();
        buffer.writeVarInt(standing.tier());
        buffer.writeUtf(standing.title());
        buffer.writeVarInt(standing.discount());
        buffer.writeUtf(standing.next());
        buffer.writeVarInt(standing.nextKills());
    }

    /** Reads a line, in the order it was written. */
    private static JournalRow read(RegistryFriendlyByteBuf buffer) {
        return new JournalRow(
                buffer.readUtf(),
                new Progress(buffer.readVarInt(), buffer.readVarInt()),
                buffer.readVarInt(),
                buffer.readBoolean(),
                buffer.readVarLong(),
                buffer.readList(BestiaryRow::readLine),
                buffer.readDouble(),
                buffer.readBoolean(),
                new Standing(
                        buffer.readVarInt(),
                        buffer.readUtf(),
                        buffer.readVarInt(),
                        buffer.readUtf(),
                        buffer.readVarInt()));
    }

    /** Writes one drop; what is unknown goes as an empty or negative value. */
    private static void writeLine(FriendlyByteBuf buffer, DropLine line) {
        buffer.writeUtf(line.item().orElse(""));
        buffer.writeEnum(line.rarity());
        buffer.writeBoolean(line.seen());
        buffer.writeDouble(line.chance().orElse(-1.0));
        buffer.writeDouble(line.average().orElse(-1.0));
        buffer.writeVarLong(line.value().orElse(-1L));
    }

    /** Reads one drop, turning those values back into nothing. */
    private static DropLine readLine(FriendlyByteBuf buffer) {
        return new DropLine(
                Optional.of(buffer.readUtf()).filter(id -> !id.isEmpty()),
                buffer.readEnum(Enums.DropRarity.class),
                buffer.readBoolean(),
                Optional.of(buffer.readDouble()).filter(chance -> chance >= 0),
                Optional.of(buffer.readDouble()).filter(average -> average >= 0),
                Optional.of(buffer.readVarLong()).filter(value -> value >= 0));
    }
}
