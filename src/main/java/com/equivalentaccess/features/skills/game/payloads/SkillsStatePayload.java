package com.equivalentaccess.features.skills.game.payloads;

import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.game.codecs.SchoolViewCodec;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: every school as the player stands in it. */
public record SkillsStatePayload(List<SchoolViewEntity> schools) implements CustomPacketPayload {
    /** Keeps its own copy of the schools. */
    public SkillsStatePayload {
        schools = List.copyOf(schools);
    }

    /** The message's registry name. */
    public static final Type<SkillsStatePayload> TYPE =
            new Type<>(ModIdFormatter.id("skills_state"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, SkillsStatePayload> CODEC =
            StreamCodec.composite(
                    SchoolViewCodec.CODEC.apply(ByteBufCodecs.list()),
                    SkillsStatePayload::schools,
                    SkillsStatePayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
