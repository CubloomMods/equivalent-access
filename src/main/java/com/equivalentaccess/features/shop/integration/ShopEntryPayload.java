package com.equivalentaccess.features.shop.integration;

import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/**
 * One row as the player sees it.
 *
 * @param lock why it cannot be bought, empty when it can
 * @param owned whether the player already has it
 * @param teaches whether it runs commands instead of giving its stack
 */
public record ShopEntryPayload(
        String id,
        String category,
        ItemStack stack,
        String name,
        String note,
        long price,
        String lock,
        String lockBrief,
        int bought,
        int limit,
        boolean owned,
        boolean teaches,
        List<String> details) {
    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ShopEntryPayload> CODEC =
            StreamCodec.of(ShopEntryPayload::write, ShopEntryPayload::read);

    /** Same entry in the same state: used to decide whether the screen must be rebuilt. */
    public boolean sameView(ShopEntryPayload other) {
        return id.equals(other.id)
                && lock.equals(other.lock)
                && lockBrief.equals(other.lockBrief)
                && bought == other.bought
                && price == other.price
                && owned == other.owned;
    }

    private static void write(RegistryFriendlyByteBuf buf, ShopEntryPayload e) {
        buf.writeUtf(e.id());
        buf.writeUtf(e.category());
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, e.stack());
        buf.writeUtf(e.name());
        buf.writeUtf(e.note());
        buf.writeVarLong(e.price());
        buf.writeUtf(e.lock());
        buf.writeUtf(e.lockBrief());
        buf.writeVarInt(e.bought());
        buf.writeVarInt(e.limit());
        buf.writeBoolean(e.owned());
        buf.writeBoolean(e.teaches());
        buf.writeCollection(e.details(), FriendlyByteBuf::writeUtf);
    }

    private static ShopEntryPayload read(RegistryFriendlyByteBuf buf) {
        return new ShopEntryPayload(
                buf.readUtf(),
                buf.readUtf(),
                ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
                buf.readUtf(),
                buf.readUtf(),
                buf.readVarLong(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readList(FriendlyByteBuf::readUtf));
    }
}
