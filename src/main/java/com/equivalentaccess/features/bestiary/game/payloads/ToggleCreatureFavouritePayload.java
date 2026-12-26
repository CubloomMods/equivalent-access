package com.equivalentaccess.features.bestiary.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: pin this creature, or take its pin off. */
public record ToggleCreatureFavouritePayload(String entityId) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<ToggleCreatureFavouritePayload> TYPE =
            new Type<>(ModIdFormatter.id("bestiary_favourite"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleCreatureFavouritePayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    ToggleCreatureFavouritePayload::entityId,
                    ToggleCreatureFavouritePayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
