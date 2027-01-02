package com.equivalentaccess.features.chronicle.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: stories that have just filled, by the names players read. */
public record ChronicleFullPayload(List<String> names) implements CustomPacketPayload {
    /** Keeps its own copy of the names. */
    public ChronicleFullPayload {
        names = List.copyOf(names);
    }

    /** The message id. */
    public static final Type<ChronicleFullPayload> TYPE =
            new Type<>(ModIdFormatter.id("chronicle_full"));

    /** How it travels. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ChronicleFullPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
                    ChronicleFullPayload::names,
                    ChronicleFullPayload::new);

    /** The message id. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
