package com.equivalentaccess.features.codex.game.payloads;

import com.equivalentaccess.features.economy.domain.entities.CoinEntity;
import com.equivalentaccess.features.economy.domain.entities.MoneyEntity;
import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** How the pack's coins go over the network. */
public final class CoinDto {
    /** Writes and reads every coin, lowest first. */
    public static final StreamCodec<RegistryFriendlyByteBuf, MoneyEntity> MONEY =
            StreamCodec.of(
                    (buffer, money) -> buffer.writeCollection(money.coins(), CoinDto::write),
                    buffer -> new MoneyEntity(buffer.readList(CoinDto::read)));

    /** Holds the codec only: never made. */
    private CoinDto() {}

    /** One coin. */
    private static void write(FriendlyByteBuf buffer, CoinEntity coin) {
        buffer.writeUtf(coin.name());
        buffer.writeUtf(coin.icon().orElse(""));
        buffer.writeUtf(coin.symbol());
        buffer.writeBoolean(coin.before());
        buffer.writeVarLong(coin.value());
    }

    /** The coin written. */
    private static CoinEntity read(FriendlyByteBuf buffer) {
        String name = buffer.readUtf();
        Optional<String> icon = Optional.of(buffer.readUtf()).filter(i -> !i.isEmpty());
        return new CoinEntity(
                name, icon, buffer.readUtf(), buffer.readBoolean(), buffer.readVarLong());
    }
}
