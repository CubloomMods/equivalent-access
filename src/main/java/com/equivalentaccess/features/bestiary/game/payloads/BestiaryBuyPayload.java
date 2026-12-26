package com.equivalentaccess.features.bestiary.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: sell me that many sigils. The price is the server's. */
public record BestiaryBuyPayload(String entityId, int count) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<BestiaryBuyPayload> TYPE =
            new Type<>(ModIdFormatter.id("bestiary_buy"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, BestiaryBuyPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    BestiaryBuyPayload::entityId,
                    ByteBufCodecs.VAR_INT,
                    BestiaryBuyPayload::count,
                    BestiaryBuyPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
