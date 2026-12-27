package com.equivalentaccess.features.codex.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: buy a learned item.
 *
 * @param containerId the open menu the click was made in
 * @param itemId what to buy
 * @param wholeStack a stack to the inventory instead of one to the cursor
 */
public record BuyPayload(int containerId, String itemId, boolean wholeStack)
        implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<BuyPayload> TYPE = new Type<>(ModIdFormatter.id("buy"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, BuyPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    BuyPayload::containerId,
                    ByteBufCodecs.STRING_UTF8,
                    BuyPayload::itemId,
                    ByteBufCodecs.BOOL,
                    BuyPayload::wholeStack,
                    BuyPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
