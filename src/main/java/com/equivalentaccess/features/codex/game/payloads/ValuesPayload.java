package com.equivalentaccess.features.codex.game.payloads;

import com.equivalentaccess.features.codex.game.dtos.ItemValueDto;
import com.equivalentaccess.features.economy.domain.entities.MoneyEntity;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: every item and the percentages, so that hovering can show prices. */
public record ValuesPayload(
        List<ItemValueDto> items, int buyPercent, int sellPercent, MoneyEntity money)
        implements CustomPacketPayload {
    /** Keeps its own copy. */
    public ValuesPayload {
        items = List.copyOf(items);
    }

    /** The message's registry name. */
    public static final Type<ValuesPayload> TYPE = new Type<>(ModIdFormatter.id("values"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ValuesPayload> CODEC =
            StreamCodec.composite(
                    ItemValueDto.CODEC.apply(ByteBufCodecs.list()),
                    ValuesPayload::items,
                    ByteBufCodecs.VAR_INT,
                    ValuesPayload::buyPercent,
                    ByteBufCodecs.VAR_INT,
                    ValuesPayload::sellPercent,
                    CoinDto.MONEY,
                    ValuesPayload::money,
                    ValuesPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
