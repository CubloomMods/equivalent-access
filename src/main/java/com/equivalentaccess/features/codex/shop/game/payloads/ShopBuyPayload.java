package com.equivalentaccess.features.codex.shop.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: "buy this entry". */
public record ShopBuyPayload(String shopId, String entryId) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<ShopBuyPayload> TYPE = new Type<>(ModIdFormatter.id("shop_buy"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ShopBuyPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    ShopBuyPayload::shopId,
                    ByteBufCodecs.STRING_UTF8,
                    ShopBuyPayload::entryId,
                    ShopBuyPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
