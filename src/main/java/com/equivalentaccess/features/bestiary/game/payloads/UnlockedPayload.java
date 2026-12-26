package com.equivalentaccess.features.bestiary.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: a kill just unlocked this creature's sigil. */
public record UnlockedPayload(String entityId) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<UnlockedPayload> TYPE =
            new Type<>(ModIdFormatter.id("bestiary_unlocked"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, UnlockedPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, UnlockedPayload::entityId, UnlockedPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
