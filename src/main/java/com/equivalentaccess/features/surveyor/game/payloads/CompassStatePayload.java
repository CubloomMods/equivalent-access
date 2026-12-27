package com.equivalentaccess.features.surveyor.game.payloads;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceFactsEntity;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: every place the player's page lists. */
public record CompassStatePayload(List<CompassRowEntity> rows) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<CompassStatePayload> TYPE =
            new Type<>(ModIdFormatter.id("compass_state"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, CompassStatePayload> CODEC =
            StreamCodec.of(CompassStatePayload::write, CompassStatePayload::read);

    /** Keeps its own copy of the rows. */
    public CompassStatePayload {
        rows = List.copyOf(rows);
    }

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** Writes every row. */
    private static void write(RegistryFriendlyByteBuf buffer, CompassStatePayload state) {
        buffer.writeVarInt(state.rows.size());
        for (CompassRowEntity row : state.rows) {
            buffer.writeUtf(row.id());
            buffer.writeOptional(row.name(), (out, name) -> out.writeUtf(name));
            buffer.writeVarLong(row.price());
            buffer.writeUtf(row.category());
            buffer.writeUtf(row.mod());
            buffer.writeCollection(row.dimensions(), (out, each) -> out.writeUtf(each));
            buffer.writeEnum(row.standing());
            buffer.writeBoolean(row.favourite());
            buffer.writeUtf(row.look());
            buffer.writeOptional(row.facts().danger(), (out, each) -> out.writeVarInt(each));
            writeTexts(buffer, row.facts().residents());
            writeTexts(buffer, row.facts().loot());
            writeTexts(buffer, row.facts().only());
            buffer.writeOptional(row.facts().description(), (out, each) -> out.writeUtf(each));
            writeTexts(buffer, row.toLearn());
        }
    }

    /** Reads what was written. */
    private static CompassStatePayload read(RegistryFriendlyByteBuf buffer) {
        int count = buffer.readVarInt();
        List<CompassRowEntity> rows = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            rows.add(
                    new CompassRowEntity(
                            buffer.readUtf(),
                            buffer.readOptional(in -> in.readUtf()),
                            buffer.readVarLong(),
                            buffer.readUtf(),
                            buffer.readUtf(),
                            buffer.readCollection(ArrayList::new, in -> in.readUtf()),
                            buffer.readEnum(Enums.CompassStanding.class),
                            buffer.readBoolean(),
                            buffer.readUtf(),
                            new PlaceFactsEntity(
                                    buffer.readOptional(in -> in.readVarInt()),
                                    readTexts(buffer),
                                    readTexts(buffer),
                                    readTexts(buffer),
                                    buffer.readOptional(in -> in.readUtf())),
                            readTexts(buffer)));
        }
        return new CompassStatePayload(rows);
    }

    /** A list of texts. */
    private static void writeTexts(RegistryFriendlyByteBuf buffer, List<String> texts) {
        buffer.writeCollection(texts, (out, each) -> out.writeUtf(each));
    }

    /** Reads a list of texts. */
    private static List<String> readTexts(RegistryFriendlyByteBuf buffer) {
        return buffer.readCollection(ArrayList::new, in -> in.readUtf());
    }
}
