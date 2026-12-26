package com.equivalentaccess.features.codex.shop.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: everything one shop tab shows. */
public record ShopStatePayload(
        String shopId,
        String title,
        List<ShopCategoryPayload> categories,
        List<ShopEntryPayload> entries)
        implements CustomPacketPayload {
    /** Keeps its own copies of what it is given. */
    public ShopStatePayload {
        categories = List.copyOf(categories);
        entries = List.copyOf(entries);
    }

    /** The message's registry name. */
    public static final Type<ShopStatePayload> TYPE = new Type<>(ModIdFormatter.id("shop_state"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ShopStatePayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    ShopStatePayload::shopId,
                    ByteBufCodecs.STRING_UTF8,
                    ShopStatePayload::title,
                    ShopCategoryPayload.CODEC.apply(ByteBufCodecs.list()),
                    ShopStatePayload::categories,
                    ShopEntryPayload.CODEC.apply(ByteBufCodecs.list()),
                    ShopStatePayload::entries,
                    ShopStatePayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
