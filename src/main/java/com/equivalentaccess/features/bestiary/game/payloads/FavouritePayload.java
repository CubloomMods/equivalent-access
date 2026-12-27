package com.equivalentaccess.features.bestiary.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client: whether a creature is now pinned. Small enough to answer every click at once,
 * unlike the whole journal.
 */
public record FavouritePayload(String entityId, boolean pinned) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<FavouritePayload> TYPE =
            new Type<>(ModIdFormatter.id("bestiary_pinned"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, FavouritePayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    FavouritePayload::entityId,
                    ByteBufCodecs.BOOL,
                    FavouritePayload::pinned,
                    FavouritePayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
