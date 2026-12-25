package com.equivalentaccess.features.shop.integration;

import com.equivalentaccess.EquivalentAccess;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

/** Messages of the shop screens. */
public final class ShopPayloads {
    private ShopPayloads() {}

    /** Client to server: "send me this shop's current state". */
    public record Request(String shopId) implements CustomPacketPayload {
        public static final Type<Request> TYPE = new Type<>(EquivalentAccess.id("shop_request"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Request> CODEC =
                StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Request::shopId, Request::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Client to server: "buy this entry". */
    public record Buy(String shopId, String entryId) implements CustomPacketPayload {
        public static final Type<Buy> TYPE = new Type<>(EquivalentAccess.id("shop_buy"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Buy> CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.STRING_UTF8,
                        Buy::shopId,
                        ByteBufCodecs.STRING_UTF8,
                        Buy::entryId,
                        Buy::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record Category(String id, String name, String icon) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Category> CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.STRING_UTF8,
                        Category::id,
                        ByteBufCodecs.STRING_UTF8,
                        Category::name,
                        ByteBufCodecs.STRING_UTF8,
                        Category::icon,
                        Category::new);
    }

    /**
     * One row as the player sees it: the real stack, the price, a lock reason ("" when unlocked)
     * and whether they already have it.
     */
    public record Entry(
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
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> CODEC =
                StreamCodec.of(
                        (buf, e) -> {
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
                        },
                        buf ->
                                new Entry(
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
                                        buf.readList(FriendlyByteBuf::readUtf)));

        /** Same entry, same state: used to decide if the screen must be rebuilt. */
        public boolean sameView(Entry o) {
            return id.equals(o.id)
                    && lock.equals(o.lock)
                    && lockBrief.equals(o.lockBrief)
                    && bought == o.bought
                    && price == o.price
                    && owned == o.owned;
        }
    }

    /** Server to client: everything one shop tab shows. */
    public record State(String shopId, String title, List<Category> categories, List<Entry> entries)
            implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(EquivalentAccess.id("shop_state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.STRING_UTF8,
                        State::shopId,
                        ByteBufCodecs.STRING_UTF8,
                        State::title,
                        Category.CODEC.apply(ByteBufCodecs.list()),
                        State::categories,
                        Entry.CODEC.apply(ByteBufCodecs.list()),
                        State::entries,
                        State::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
