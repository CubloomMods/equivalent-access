package com.equivalentaccess.features.bestiary.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client: how a purchase of sigils went.
 *
 * @param count how many were bought, 0 when refused
 * @param refusal the failure's name when refused, else empty
 */
public record PurchasePayload(int count, String refusal) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<PurchasePayload> TYPE =
            new Type<>(ModIdFormatter.id("bestiary_purchase"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, PurchasePayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    PurchasePayload::count,
                    ByteBufCodecs.STRING_UTF8,
                    PurchasePayload::refusal,
                    PurchasePayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
