package com.equivalentaccess.features.bestiary.game.services;

import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.bestiary.domain.usecases.BuySigilParams;
import com.equivalentaccess.features.bestiary.domain.usecases.BuySigilUseCase;
import com.equivalentaccess.features.bestiary.game.payloads.PurchasePayload;
import com.equivalentaccess.features.bestiary.game.repositories.PlayerKillBookRepository;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;

/** Sells Summoning Sigils to players. */
public final class SigilSaleService {
    /** Whether the world has the Bestiary on. */
    private final BooleanSupplier offered;

    /** Settings and prices of creatures. */
    private final SigilOffersService offers;

    /** The players' money. */
    private final AccountsService accounts;

    /** Checks and charges a purchase. */
    private final BuySigilUseCase buy = new BuySigilUseCase();

    /** Sells at the prices of {@code offers}, paid from {@code accounts}. */
    public SigilSaleService(
            SigilOffersService offers, AccountsService accounts, BooleanSupplier offered) {
        this.offers = offers;
        this.accounts = accounts;
        this.offered = offered;
    }

    /** Sells sigils if the server's own rules allow it, and says how it went. */
    public void buy(ServerPlayer player, String entityId, int count) {
        ResourceLocation target = ResourceLocation.tryParse(entityId);
        if (!offered.getAsBoolean() || target == null || !CreatureCatalogService.has(entityId)) {
            return;
        }
        Optional<Failure> failure =
                buy.execute(
                        new BuySigilParams(
                                offers.settings(entityId),
                                new PlayerKillBookRepository(player).of(entityId),
                                offers.offer(entityId).price(),
                                count,
                                accounts.of(player),
                                many ->
                                        ItemHandlerHelper.giveItemToPlayer(
                                                player, SigilService.of(target, many))));
        PacketDistributor.sendToPlayer(
                player,
                new PurchasePayload(
                        failure.isEmpty() ? count : 0,
                        failure.map(f -> f.reason().name()).orElse("")));
    }
}
