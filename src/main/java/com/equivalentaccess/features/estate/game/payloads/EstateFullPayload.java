package com.equivalentaccess.features.estate.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: holdings that have just filled, by the names players read. */
public record EstateFullPayload(List<String> names) implements CustomPacketPayload {
    /** Keeps its own copy of the names. */
    public EstateFullPayload {
        names = List.copyOf(names);
    }

    /** The message id. */
    public static final Type<EstateFullPayload> TYPE = new Type<>(ModIdFormatter.id("estate_full"));

    /** How it travels. */
    public static final StreamCodec<RegistryFriendlyByteBuf, EstateFullPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
                    EstateFullPayload::names,
                    EstateFullPayload::new);

    /** The message id. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
