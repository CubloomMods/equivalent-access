package com.equivalentaccess.features.account;

import com.equivalentaccess.shared.platform.ModIds;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: every item the player has learned. */
public record LearnedPayload(List<String> itemIds) implements CustomPacketPayload {
    /** Keeps its own copy. */
    public LearnedPayload {
        itemIds = List.copyOf(itemIds);
    }

    /** The message's registry name. */
    public static final Type<LearnedPayload> TYPE = new Type<>(ModIds.id("learned"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, LearnedPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
                    LearnedPayload::itemIds,
                    LearnedPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
