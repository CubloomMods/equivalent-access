package com.equivalentaccess.features.bestiary.game.codecs;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.domain.entities.DropLineEntity;
import com.equivalentaccess.features.bestiary.domain.entities.JournalRowEntity;
import com.equivalentaccess.features.bestiary.domain.entities.ProgressEntity;
import com.equivalentaccess.features.bestiary.domain.entities.StandingEntity;
import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** How a {@link JournalRowEntity} goes over the network. */
public final class BestiaryRowCodec {
    /** How one journal line travels to a client. */
    public static final StreamCodec<RegistryFriendlyByteBuf, JournalRowEntity> CODEC =
            StreamCodec.of(BestiaryRowCodec::write, BestiaryRowCodec::read);

    /** Holds functions only: never made. */
    private BestiaryRowCodec() {}

    /** Writes a line. */
    private static void write(RegistryFriendlyByteBuf buffer, JournalRowEntity row) {
        buffer.writeUtf(row.id());
        buffer.writeVarInt(row.progress().defeated());
        buffer.writeVarInt(row.progress().fromSigils());
        buffer.writeVarInt(row.needed());
        buffer.writeBoolean(row.sigil());
        buffer.writeVarLong(row.price());
        buffer.writeCollection(row.drops(), (out, line) -> writeLine(out, line));
        buffer.writeDouble(row.portraitScale());
        buffer.writeBoolean(row.favourite());
        StandingEntity standing = row.standing();
        buffer.writeVarInt(standing.tier());
        buffer.writeUtf(standing.title());
        buffer.writeVarInt(standing.discount());
        buffer.writeUtf(standing.next());
        buffer.writeVarInt(standing.nextKills());
    }

    /** Reads a line, in the order it was written. */
    private static JournalRowEntity read(RegistryFriendlyByteBuf buffer) {
        return new JournalRowEntity(
                buffer.readUtf(),
                new ProgressEntity(buffer.readVarInt(), buffer.readVarInt()),
                buffer.readVarInt(),
                buffer.readBoolean(),
                buffer.readVarLong(),
                buffer.readList(BestiaryRowCodec::readLine),
                buffer.readDouble(),
                buffer.readBoolean(),
                new StandingEntity(
                        buffer.readVarInt(),
                        buffer.readUtf(),
                        buffer.readVarInt(),
                        buffer.readUtf(),
                        buffer.readVarInt()));
    }

    /** Writes one drop; what is unknown goes as an empty or negative value. */
    private static void writeLine(FriendlyByteBuf buffer, DropLineEntity line) {
        buffer.writeUtf(line.item().orElse(""));
        buffer.writeEnum(line.rarity());
        buffer.writeBoolean(line.seen());
        buffer.writeDouble(line.chance().orElse(-1.0));
        buffer.writeDouble(line.average().orElse(-1.0));
        buffer.writeVarLong(line.value().orElse(-1L));
    }

    /** Reads one drop, turning those values back into nothing. */
    private static DropLineEntity readLine(FriendlyByteBuf buffer) {
        return new DropLineEntity(
                Optional.of(buffer.readUtf()).filter(id -> !id.isEmpty()),
                buffer.readEnum(Enums.DropRarity.class),
                buffer.readBoolean(),
                Optional.of(buffer.readDouble()).filter(chance -> chance >= 0),
                Optional.of(buffer.readDouble()).filter(average -> average >= 0),
                Optional.of(buffer.readVarLong()).filter(value -> value >= 0));
    }
}
