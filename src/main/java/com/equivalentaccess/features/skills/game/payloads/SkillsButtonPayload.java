package com.equivalentaccess.features.skills.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: "press the pack's button on this skill". */
public record SkillsButtonPayload(String schoolId, String skillId) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<SkillsButtonPayload> TYPE =
            new Type<>(ModIdFormatter.id("skills_button"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, SkillsButtonPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    SkillsButtonPayload::schoolId,
                    ByteBufCodecs.STRING_UTF8,
                    SkillsButtonPayload::skillId,
                    SkillsButtonPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
