package com.equivalentaccess.features.estate.game.payloads;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

/** Client to server: "buy this many of this holding". */
public record EstateBuyPayload(String holdingId, Enums.BuyAmount amount)
        implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<EstateBuyPayload> TYPE = new Type<>(ModIdFormatter.id("estate_buy"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, EstateBuyPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    EstateBuyPayload::holdingId,
                    NeoForgeStreamCodecs.enumCodec(Enums.BuyAmount.class),
                    EstateBuyPayload::amount,
                    EstateBuyPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
