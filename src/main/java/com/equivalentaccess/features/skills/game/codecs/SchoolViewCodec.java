package com.equivalentaccess.features.skills.game.codecs;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.skills.domain.entities.NeedEntity;
import com.equivalentaccess.features.skills.domain.entities.RankViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillTextEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillViewEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** How a school view goes over the network; each part is read in the order it is written. */
public final class SchoolViewCodec {
    /** Holds functions only: never made. */
    private SchoolViewCodec() {}

    /** The codec of one school. */
    public static final StreamCodec<RegistryFriendlyByteBuf, SchoolViewEntity> CODEC =
            StreamCodec.of(SchoolViewCodec::write, SchoolViewCodec::read);

    /** Writes a school. */
    private static void write(RegistryFriendlyByteBuf buf, SchoolViewEntity s) {
        buf.writeUtf(s.id());
        buf.writeUtf(s.name());
        buf.writeUtf(s.iconJson());
        buf.writeInt(s.color());
        buf.writeCollection(s.ranks(), SchoolViewCodec::writeRank);
    }

    /** Reads a school. */
    private static SchoolViewEntity read(RegistryFriendlyByteBuf buf) {
        return new SchoolViewEntity(
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readInt(),
                buf.readList(SchoolViewCodec::readRank));
    }

    /** Writes a rank. */
    private static void writeRank(FriendlyByteBuf buf, RankViewEntity r) {
        buf.writeUtf(r.name());
        buf.writeInt(r.color());
        buf.writeBoolean(r.sealed());
        buf.writeBoolean(r.open());
        buf.writeVarLong(r.price());
        buf.writeCollection(r.needs(), SchoolViewCodec::writeNeed);
        buf.writeBoolean(r.ready());
        buf.writeCollection(r.skills(), SchoolViewCodec::writeSkill);
        buf.writeBoolean(r.earned());
        buf.writeUtf(r.description());
    }

    /** Reads a rank. */
    private static RankViewEntity readRank(FriendlyByteBuf buf) {
        return new RankViewEntity(
                buf.readUtf(),
                buf.readInt(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readVarLong(),
                buf.readList(SchoolViewCodec::readNeed),
                buf.readBoolean(),
                buf.readList(SchoolViewCodec::readSkill),
                buf.readBoolean(),
                buf.readUtf());
    }

    /** Writes a skill. */
    private static void writeSkill(FriendlyByteBuf buf, SkillViewEntity s) {
        buf.writeUtf(s.id());
        buf.writeUtf(s.name());
        buf.writeUtf(s.iconJson());
        buf.writeUtf(s.note());
        buf.writeEnum(s.state());
        buf.writeVarLong(s.price());
        buf.writeCollection(s.needs(), SchoolViewCodec::writeNeed);
        buf.writeBoolean(s.ready());
        buf.writeUtf(s.also());
        buf.writeUtf(s.buttonLabel());
        buf.writeUtf(s.buttonSchool());
        buf.writeUtf(s.text().description());
        buf.writeUtf(s.text().chant());
    }

    /** Reads a skill. */
    private static SkillViewEntity readSkill(FriendlyByteBuf buf) {
        return new SkillViewEntity(
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readEnum(Enums.SkillState.class),
                buf.readVarLong(),
                buf.readList(SchoolViewCodec::readNeed),
                buf.readBoolean(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                new SkillTextEntity(buf.readUtf(), buf.readUtf()));
    }

    /** Writes one line of a card. */
    private static void writeNeed(FriendlyByteBuf buf, NeedEntity n) {
        buf.writeUtf(n.subject());
        buf.writeUtf(n.label());
        buf.writeUtf(n.icon());
        buf.writeVarLong(n.have());
        buf.writeVarLong(n.need());
        buf.writeBoolean(n.met());
    }

    /** Reads one line of a card. */
    private static NeedEntity readNeed(FriendlyByteBuf buf) {
        return new NeedEntity(
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readVarLong(),
                buf.readVarLong(),
                buf.readBoolean());
    }
}
