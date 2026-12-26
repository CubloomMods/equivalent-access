package com.equivalentaccess.features.codex.shop.game.payloads;

import java.util.List;
import java.util.Optional;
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
        Optional<String> category,
        ItemStack stack,
        Optional<String> name,
        Optional<String> note,
        long price,
        Optional<String> lock,
        Optional<String> lockBrief,
        int bought,
        int limit,
        boolean owned,
        boolean teaches,
        List<String> details) {
    /** Keeps its own copies of what it is given. */
    public ShopEntryPayload {
        details = List.copyOf(details);
    }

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

    /** Writes one entry. */
    private static void write(RegistryFriendlyByteBuf buf, ShopEntryPayload e) {
        buf.writeUtf(e.id());
        buf.writeUtf(e.category().orElse(""));
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, e.stack());
        buf.writeUtf(e.name().orElse(""));
        buf.writeUtf(e.note().orElse(""));
        buf.writeVarLong(e.price());
        buf.writeUtf(e.lock().orElse(""));
        buf.writeUtf(e.lockBrief().orElse(""));
        buf.writeVarInt(e.bought());
        buf.writeVarInt(e.limit());
        buf.writeBoolean(e.owned());
        buf.writeBoolean(e.teaches());
        buf.writeCollection(e.details(), FriendlyByteBuf::writeUtf);
    }

    /** Reads one entry, in the order it was written. */
    private static ShopEntryPayload read(RegistryFriendlyByteBuf buf) {
        return new ShopEntryPayload(
                buf.readUtf(),
                optional(buf),
                ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
                optional(buf),
                optional(buf),
                buf.readVarLong(),
                optional(buf),
                optional(buf),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readList(FriendlyByteBuf::readUtf));
    }

    // An empty string on the wire stands for a missing value.
    /** A text, with an empty one meaning none. */
    private static Optional<String> optional(RegistryFriendlyByteBuf buf) {
        return Optional.of(buf.readUtf()).filter(t -> !t.isEmpty());
    }
}
