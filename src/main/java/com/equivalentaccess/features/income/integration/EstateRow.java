package com.equivalentaccess.features.income.integration;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * One holding as the server tells it to its owner. Money is in copper.
 *
 * @param id the holding
 * @param name what the player reads
 * @param icon an item id
 * @param owned how many the player has
 * @param cost the price of one more
 * @param tenCost the price of ten more
 * @param allCount how many more the balance reaches
 * @param allCost the price of those
 * @param income what they yield a minute
 * @param gain what one more would add to that
 * @param stored what waits to be collected
 * @param capacity the most it holds; 0 when it pays straight out
 * @param bonusAt the number owned that reaches the next tier; 0 when none is left
 * @param bonusPercent what that tier adds to the yield
 * @param scene the picture of its page
 * @param stage how far that picture has grown, 1 to 4
 */
public record EstateRow(
        String id,
        String name,
        String icon,
        int owned,
        long cost,
        long tenCost,
        int allCount,
        long allCost,
        long income,
        long gain,
        long stored,
        long capacity,
        int bonusAt,
        int bonusPercent,
        String scene,
        int stage) {
    /** How it travels: the fields in order. */
    public static final StreamCodec<RegistryFriendlyByteBuf, EstateRow> CODEC =
            StreamCodec.of(EstateRow::write, EstateRow::read);

    /** Puts a row on the wire. */
    private static void write(RegistryFriendlyByteBuf buf, EstateRow row) {
        buf.writeUtf(row.id);
        buf.writeUtf(row.name);
        buf.writeUtf(row.icon);
        buf.writeVarInt(row.owned);
        buf.writeVarLong(row.cost);
        buf.writeVarLong(row.tenCost);
        buf.writeVarInt(row.allCount);
        buf.writeVarLong(row.allCost);
        buf.writeVarLong(row.income);
        buf.writeVarLong(row.gain);
        buf.writeVarLong(row.stored);
        buf.writeVarLong(row.capacity);
        buf.writeVarInt(row.bonusAt);
        buf.writeVarInt(row.bonusPercent);
        buf.writeUtf(row.scene);
        buf.writeVarInt(row.stage);
    }

    /** Takes a row off the wire, in the order it was written. */
    private static EstateRow read(RegistryFriendlyByteBuf buf) {
        return new EstateRow(
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readVarInt(),
                buf.readVarLong(),
                buf.readVarLong(),
                buf.readVarInt(),
                buf.readVarLong(),
                buf.readVarLong(),
                buf.readVarLong(),
                buf.readVarLong(),
                buf.readVarLong(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readUtf(),
                buf.readVarInt());
    }
}
