package com.equivalentaccess.features.bestiary.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: whether the pack has the Bestiary page. */
public record BestiaryOfferedPayload(boolean offered) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<BestiaryOfferedPayload> TYPE =
            new Type<>(ModIdFormatter.id("bestiary_offered"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, BestiaryOfferedPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL,
                    BestiaryOfferedPayload::offered,
                    BestiaryOfferedPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
