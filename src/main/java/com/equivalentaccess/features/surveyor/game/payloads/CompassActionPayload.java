package com.equivalentaccess.features.surveyor.game.payloads;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

/** Client to server: "buy, take or return the compass of this place". */
public record CompassActionPayload(String place, Enums.CompassAction action)
        implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<CompassActionPayload> TYPE =
            new Type<>(ModIdFormatter.id("compass_action"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, CompassActionPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    CompassActionPayload::place,
                    NeoForgeStreamCodecs.enumCodec(Enums.CompassAction.class),
                    CompassActionPayload::action,
                    CompassActionPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
