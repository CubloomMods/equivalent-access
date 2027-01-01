package com.equivalentaccess.features.chronicle.game.payloads;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

/** Client to server: "buy this many of this story". */
public record ChronicleBuyPayload(String storyId, Enums.BuyAmount amount)
        implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<ChronicleBuyPayload> TYPE =
            new Type<>(ModIdFormatter.id("chronicle_buy"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ChronicleBuyPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    ChronicleBuyPayload::storyId,
                    NeoForgeStreamCodecs.enumCodec(Enums.BuyAmount.class),
                    ChronicleBuyPayload::amount,
                    ChronicleBuyPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
