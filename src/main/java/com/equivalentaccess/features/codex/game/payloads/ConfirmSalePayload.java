package com.equivalentaccess.features.codex.game.payloads;

import com.equivalentaccess.features.codex.game.dtos.ContentLineDto;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client: ask before this sale.
 *
 * @param containerId the open menu
 * @param question which question this is, to be sent back with the answer
 * @param name what would be sold, as its stack is named
 * @param count how many of it
 * @param total what it would pay
 * @param contents what is inside, all of which is sold too
 * @param unchecked it cannot be told what else is inside, and whatever is will be destroyed
 * @param noBuyBack the item, or something inside it, cannot be bought back once sold
 */
public record ConfirmSalePayload(
        int containerId,
        int question,
        Component name,
        int count,
        long total,
        List<ContentLineDto> contents,
        boolean unchecked,
        boolean noBuyBack)
        implements CustomPacketPayload {
    /** Keeps its own copy. */
    public ConfirmSalePayload {
        contents = List.copyOf(contents);
    }

    /** The message's registry name. */
    public static final Type<ConfirmSalePayload> TYPE =
            new Type<>(ModIdFormatter.id("confirm_sale"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ConfirmSalePayload> CODEC =
            StreamCodec.of(ConfirmSalePayload::write, ConfirmSalePayload::read);

    /** How the list of contents travels. */
    private static final StreamCodec<RegistryFriendlyByteBuf, List<ContentLineDto>> CONTENTS =
            ContentLineDto.CODEC.apply(ByteBufCodecs.list());

    /** Writes the question. */
    private static void write(RegistryFriendlyByteBuf buffer, ConfirmSalePayload sale) {
        buffer.writeVarInt(sale.containerId());
        buffer.writeVarInt(sale.question());
        ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buffer, sale.name());
        buffer.writeVarInt(sale.count());
        buffer.writeVarLong(sale.total());
        CONTENTS.encode(buffer, sale.contents());
        buffer.writeBoolean(sale.unchecked());
        buffer.writeBoolean(sale.noBuyBack());
    }

    /** Reads the question, in the order it was written. */
    private static ConfirmSalePayload read(RegistryFriendlyByteBuf buffer) {
        return new ConfirmSalePayload(
                buffer.readVarInt(),
                buffer.readVarInt(),
                ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buffer),
                buffer.readVarInt(),
                buffer.readVarLong(),
                CONTENTS.decode(buffer),
                buffer.readBoolean(),
                buffer.readBoolean());
    }

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
