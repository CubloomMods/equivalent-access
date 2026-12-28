package com.equivalentaccess.features.codex.game.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.game.dtos.ValueLineDto;
import com.equivalentaccess.features.codex.game.payloads.ValuesPayload;
import com.equivalentaccess.features.economy.domain.entities.CopperEntity;
import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import com.equivalentaccess.features.economy.domain.states.MoneyState;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Keeps every client's prices current, so that any item can show them: sent when a player joins and
 * again to everyone when a value or a percentage changes.
 */
public final class ValueSyncHandler {
    /** The values to send. */
    private final PriceListService prices;

    /** The values last sent, to send only on a change. */
    private Map<String, CopperEntity> sent = Map.of();

    /** The stand-in items last sent. */
    private Map<String, String> sentSellsAs = Map.of();

    /** The percentages last sent. */
    private EconomySettingsEntity sentSettings = new EconomySettingsEntity(1, 0);

    /** Sends these prices. */
    public ValueSyncHandler(PriceListService prices) {
        this.prices = prices;
    }

    /** Listens for players joining and for the server's ticks. */
    public void register() {
        NeoForge.EVENT_BUS.addListener(
                PlayerEvent.PlayerLoggedInEvent.class,
                event -> {
                    if (event.getEntity() instanceof ServerPlayer player) {
                        PacketDistributor.sendToPlayer(player, payload());
                    }
                });
        NeoForge.EVENT_BUS.addListener(
                ServerTickEvent.Post.class,
                event -> {
                    if (event.getServer().getTickCount() % Constants.Codex.VALUE_CHECK_TICKS != 0) {
                        return;
                    }
                    Map<String, CopperEntity> values = prices.values();
                    EconomySettingsEntity settings = prices.settings();
                    Map<String, String> sellsAs = prices.sellsAs();
                    if (values.equals(sent)
                            && sellsAs.equals(sentSellsAs)
                            && settings.equals(sentSettings)) {
                        return;
                    }
                    MoneyState.replace(settings.money());
                    sentSellsAs = sellsAs;
                    sent = values;
                    sentSettings = settings;
                    PacketDistributor.sendToAllPlayers(payload());
                });
    }

    /** Everything a client needs to show prices. */
    private ValuesPayload payload() {
        EconomySettingsEntity settings = prices.settings();
        // the server writes its own messages in these coins too
        MoneyState.replace(settings.money());
        return new ValuesPayload(
                prices.values().entrySet().stream()
                        .map(e -> new ValueLineDto(e.getKey(), e.getValue()))
                        .toList(),
                prices.sellsAs(),
                settings.buyPercent(),
                settings.sellPercent(),
                settings.money());
    }
}
