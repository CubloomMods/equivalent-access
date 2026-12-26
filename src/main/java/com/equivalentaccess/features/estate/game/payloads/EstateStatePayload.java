package com.equivalentaccess.features.estate.game.payloads;

import com.equivalentaccess.features.estate.game.dtos.EstateRowDto;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client: everything the Estate tab shows.
 *
 * @param rows every holding
 * @param ratePerMinute what the player earns a minute
 * @param waiting copper stored and not yet collected
 * @param bulk how many the middle seal buys
 * @param listed how many holdings the hover over "Collect all" names
 */
public record EstateStatePayload(
        List<EstateRowDto> rows, long ratePerMinute, long waiting, int bulk, int listed)
        implements CustomPacketPayload {
    /** Keeps its own copies of what it is given. */
    public EstateStatePayload {
        rows = List.copyOf(rows);
    }

    /** The message id. */
    public static final Type<EstateStatePayload> TYPE =
            new Type<>(ModIdFormatter.id("estate_state"));

    /** How it travels. */
    public static final StreamCodec<RegistryFriendlyByteBuf, EstateStatePayload> CODEC =
            StreamCodec.composite(
                    EstateRowDto.CODEC.apply(ByteBufCodecs.list()),
                    EstateStatePayload::rows,
                    ByteBufCodecs.VAR_LONG,
                    EstateStatePayload::ratePerMinute,
                    ByteBufCodecs.VAR_LONG,
                    EstateStatePayload::waiting,
                    ByteBufCodecs.VAR_INT,
                    EstateStatePayload::bulk,
                    ByteBufCodecs.VAR_INT,
                    EstateStatePayload::listed,
                    EstateStatePayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
