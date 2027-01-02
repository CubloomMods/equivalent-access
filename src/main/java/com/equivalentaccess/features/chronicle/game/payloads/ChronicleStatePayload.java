package com.equivalentaccess.features.chronicle.game.payloads;

import com.equivalentaccess.features.chronicle.game.dtos.ChronicleRowDto;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client: everything the Chronicle tab shows.
 *
 * @param rows every story
 * @param ratePerMinute what the player earns a minute
 * @param waiting money stored and not yet collected
 * @param listed how many stories the hover over "Collect all" names
 */
public record ChronicleStatePayload(
        List<ChronicleRowDto> rows, long ratePerMinute, long waiting, int listed)
        implements CustomPacketPayload {
    /** Keeps its own copies of what it is given. */
    public ChronicleStatePayload {
        rows = List.copyOf(rows);
    }

    /** The message id. */
    public static final Type<ChronicleStatePayload> TYPE =
            new Type<>(ModIdFormatter.id("chronicle_state"));

    /** How it travels. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ChronicleStatePayload> CODEC =
            StreamCodec.composite(
                    ChronicleRowDto.CODEC.apply(ByteBufCodecs.list()),
                    ChronicleStatePayload::rows,
                    ByteBufCodecs.VAR_LONG,
                    ChronicleStatePayload::ratePerMinute,
                    ByteBufCodecs.VAR_LONG,
                    ChronicleStatePayload::waiting,
                    ByteBufCodecs.VAR_INT,
                    ChronicleStatePayload::listed,
                    ChronicleStatePayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
