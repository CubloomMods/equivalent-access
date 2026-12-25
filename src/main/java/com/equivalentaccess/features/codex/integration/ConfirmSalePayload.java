package com.equivalentaccess.features.codex.integration;

import com.equivalentaccess.shared.platform.ModIds;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client: ask before this sale.
 *
 * @param containerId the open menu
 * @param question which question this is, to be sent back with the answer
 * @param itemId what would be sold
 * @param count how many of it
 * @param total what it would pay
 * @param contents what is inside, all of which is sold too
 */
public record ConfirmSalePayload(
        int containerId,
        int question,
        String itemId,
        int count,
        long total,
        List<ContentLine> contents)
        implements CustomPacketPayload {
    /** Keeps its own copy. */
    public ConfirmSalePayload {
        contents = List.copyOf(contents);
    }

    /** The message's registry name. */
    public static final Type<ConfirmSalePayload> TYPE = new Type<>(ModIds.id("confirm_sale"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ConfirmSalePayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    ConfirmSalePayload::containerId,
                    ByteBufCodecs.VAR_INT,
                    ConfirmSalePayload::question,
                    ByteBufCodecs.STRING_UTF8,
                    ConfirmSalePayload::itemId,
                    ByteBufCodecs.VAR_INT,
                    ConfirmSalePayload::count,
                    ByteBufCodecs.VAR_LONG,
                    ConfirmSalePayload::total,
                    ContentLine.CODEC.apply(ByteBufCodecs.list()),
                    ConfirmSalePayload::contents,
                    ConfirmSalePayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
