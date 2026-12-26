package com.equivalentaccess.features.codex.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: the player's favourite and locked items. */
public record MarksPayload(List<String> favourites, List<String> locked)
        implements CustomPacketPayload {
    /** Keeps its own copies. */
    public MarksPayload {
        favourites = List.copyOf(favourites);
        locked = List.copyOf(locked);
    }

    /** The message's registry name. */
    public static final Type<MarksPayload> TYPE = new Type<>(ModIdFormatter.id("marks"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, MarksPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
                    MarksPayload::favourites,
                    ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
                    MarksPayload::locked,
                    MarksPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
