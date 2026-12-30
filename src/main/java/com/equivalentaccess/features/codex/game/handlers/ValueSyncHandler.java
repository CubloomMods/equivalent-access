package com.equivalentaccess.features.codex.game.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.game.dtos.ItemValueDto;
import com.equivalentaccess.features.codex.game.dtos.ValueRuleDto;
import com.equivalentaccess.features.codex.game.payloads.ValuesPayload;
import com.equivalentaccess.features.economy.domain.calculators.RulePoolCalculator;
import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.domain.entities.ItemValueEntity;
import com.equivalentaccess.features.economy.domain.entities.RulePoolEntity;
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

    /** The items last sent. */
    private Map<String, ItemValueEntity> sent = Map.of();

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
                    Map<String, ItemValueEntity> items = prices.items();
                    EconomySettingsEntity settings = prices.settings();
                    if (items.equals(sent) && settings.equals(sentSettings)) {
                        return;
                    }
                    MoneyState.replace(settings.money());
                    sent = items;
                    sentSettings = settings;
                    PacketDistributor.sendToAllPlayers(payload());
                });
    }

    /** Everything a client needs to show prices. */
    private ValuesPayload payload() {
        EconomySettingsEntity settings = prices.settings();
        // the server writes its own messages in these coins too
        MoneyState.replace(settings.money());
        Map<String, ItemValueEntity> items = prices.items();
        RulePoolEntity pool = RulePoolCalculator.pool(items.values());
        return new ValuesPayload(
                pool.rules().stream().map(ValueRuleDto::of).toList(),
                items.entrySet().stream()
                        .map(e -> ItemValueDto.of(e.getKey(), e.getValue(), pool))
                        .toList(),
                settings.buyPercent(),
                settings.sellPercent(),
                settings.money());
    }
}
