package com.equivalentaccess.features.chronicle.game.dtos;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * One story as the server tells it to its owner. Money is in the lowest coin.
 *
 * @param id the story
 * @param name what the player reads
 * @param icon an item id
 * @param owned how many the player has
 * @param cost the price of one more
 * @param tenCost the price of one bulk purchase
 * @param bulkCount how many that purchase buys; 0 when no more can be owned
 * @param allCount how many more the balance reaches
 * @param allCost the price of those
 * @param income what they yield a minute
 * @param gain what one more would add to that
 * @param stored what waits to be collected
 * @param capacity the most it holds; 0 when it pays straight out
 * @param tier the tier reached, counting from 1; 0 when the story has no tiers
 * @param nextAt the number owned that reaches the next tier; 0 when none is left
 * @param nextPercent what that tier adds to the yield
 * @param capMinutes how many minutes of income it stores; 0 when it pays straight out
 * @param nextCapMinutes the same from the next tier on
 * @param nextPace how prices rise from the next tier on: -1 slower, 0 the same, 1 faster
 * @param scene the picture of its page
 * @param stage how far that picture has grown, 1 to 4
 */
public record ChronicleRowDto(
        String id,
        String name,
        String icon,
        int owned,
        long cost,
        long tenCost,
        int bulkCount,
        int allCount,
        long allCost,
        long income,
        long gain,
        long stored,
        long capacity,
        int tier,
        int nextAt,
        int nextPercent,
        int capMinutes,
        int nextCapMinutes,
        int nextPace,
        String scene,
        int stage) {
    /** How it travels: the fields in order. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ChronicleRowDto> CODEC =
            StreamCodec.of(ChronicleRowDto::write, ChronicleRowDto::read);

    /** Puts a row on the wire. */
    private static void write(RegistryFriendlyByteBuf buf, ChronicleRowDto row) {
        buf.writeUtf(row.id);
        buf.writeUtf(row.name);
        buf.writeUtf(row.icon);
        buf.writeVarInt(row.owned);
        buf.writeVarLong(row.cost);
        buf.writeVarLong(row.tenCost);
        buf.writeVarInt(row.bulkCount);
        buf.writeVarInt(row.allCount);
        buf.writeVarLong(row.allCost);
        buf.writeVarLong(row.income);
        buf.writeVarLong(row.gain);
        buf.writeVarLong(row.stored);
        buf.writeVarLong(row.capacity);
        buf.writeVarInt(row.tier);
        buf.writeVarInt(row.nextAt);
        buf.writeVarInt(row.nextPercent);
        buf.writeVarInt(row.capMinutes);
        buf.writeVarInt(row.nextCapMinutes);
        buf.writeInt(row.nextPace);
        buf.writeUtf(row.scene);
        buf.writeVarInt(row.stage);
    }

    /** Takes a row off the wire, in the order it was written. */
    private static ChronicleRowDto read(RegistryFriendlyByteBuf buf) {
        return new ChronicleRowDto(
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readVarInt(),
                buf.readVarLong(),
                buf.readVarLong(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarLong(),
                buf.readVarLong(),
                buf.readVarLong(),
                buf.readVarLong(),
                buf.readVarLong(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readInt(),
                buf.readUtf(),
                buf.readVarInt());
    }
}
