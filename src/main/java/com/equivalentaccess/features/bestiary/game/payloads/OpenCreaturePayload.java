package com.equivalentaccess.features.bestiary.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: this creature's page is open, so learn its drops first. */
public record OpenCreaturePayload(String entityId) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<OpenCreaturePayload> TYPE =
            new Type<>(ModIdFormatter.id("bestiary_open"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenCreaturePayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    OpenCreaturePayload::entityId,
                    OpenCreaturePayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
