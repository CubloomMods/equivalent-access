package com.equivalentaccess.features.codex.shop.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: "send me this shop's current state". */
public record ShopRequestPayload(String shopId) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<ShopRequestPayload> TYPE =
            new Type<>(ModIdFormatter.id("shop_request"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ShopRequestPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, ShopRequestPayload::shopId, ShopRequestPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
