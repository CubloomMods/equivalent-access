package com.equivalentaccess.features.codex.shop.game.payloads;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** One category as a shop tab shows it. */
public record ShopCategoryPayload(String id, String name, String icon) {
    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ShopCategoryPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    ShopCategoryPayload::id,
                    ByteBufCodecs.STRING_UTF8,
                    ShopCategoryPayload::name,
                    ByteBufCodecs.STRING_UTF8,
                    ShopCategoryPayload::icon,
                    ShopCategoryPayload::new);
}
