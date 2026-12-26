package com.equivalentaccess.features.bestiary.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client: a kill just reached a milestone of this creature.
 *
 * @param coins copper it paid
 * @param sound the sound event the pack named, empty for the usual one
 */
public record MilestonePayload(String entityId, String name, int discount, long coins, String sound)
        implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<MilestonePayload> TYPE =
            new Type<>(ModIdFormatter.id("bestiary_milestone"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, MilestonePayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    MilestonePayload::entityId,
                    ByteBufCodecs.STRING_UTF8,
                    MilestonePayload::name,
                    ByteBufCodecs.VAR_INT,
                    MilestonePayload::discount,
                    ByteBufCodecs.VAR_LONG,
                    MilestonePayload::coins,
                    ByteBufCodecs.STRING_UTF8,
                    MilestonePayload::sound,
                    MilestonePayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
