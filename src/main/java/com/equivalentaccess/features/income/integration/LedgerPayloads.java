package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.EquivalentAccess;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** The three small messages of the Ledger screen. */
public final class LedgerPayloads {
    private LedgerPayloads() {}

    /** Client to server: "send me my ledger". */
    public record Request() implements CustomPacketPayload {
        public static final Type<Request> TYPE = new Type<>(EquivalentAccess.id("ledger_request"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Request> CODEC =
                StreamCodec.unit(new Request());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Client to server: "buy one of this generator". */
    public record Buy(String generatorId) implements CustomPacketPayload {
        public static final Type<Buy> TYPE = new Type<>(EquivalentAccess.id("ledger_buy"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Buy> CODEC =
                StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Buy::generatorId, Buy::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record Row(String id, String name, String icon, long cost, long income, int owned) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Row> CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.STRING_UTF8,
                        Row::id,
                        ByteBufCodecs.STRING_UTF8,
                        Row::name,
                        ByteBufCodecs.STRING_UTF8,
                        Row::icon,
                        ByteBufCodecs.VAR_LONG,
                        Row::cost,
                        ByteBufCodecs.VAR_LONG,
                        Row::income,
                        ByteBufCodecs.VAR_INT,
                        Row::owned,
                        Row::new);
    }

    /** Server to client: everything the screen shows. */
    public record State(List<Row> rows, long emc, long ratePerMinute, long earned)
            implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(EquivalentAccess.id("ledger_state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC =
                StreamCodec.composite(
                        Row.CODEC.apply(ByteBufCodecs.list()),
                        State::rows,
                        ByteBufCodecs.VAR_LONG,
                        State::emc,
                        ByteBufCodecs.VAR_LONG,
                        State::ratePerMinute,
                        ByteBufCodecs.VAR_LONG,
                        State::earned,
                        State::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
