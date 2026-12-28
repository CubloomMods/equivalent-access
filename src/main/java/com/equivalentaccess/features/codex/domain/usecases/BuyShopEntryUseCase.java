package com.equivalentaccess.features.codex.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.codex.domain.entities.ShopEntity;
import com.equivalentaccess.features.codex.domain.entities.ShopEntryEntity;
import com.equivalentaccess.features.codex.domain.repositories.ShopRepository;
import com.equivalentaccess.features.economy.domain.calculators.RequirementsCalculator;
import com.equivalentaccess.features.economy.domain.gateways.FactGateway;
import com.equivalentaccess.features.economy.domain.usecases.ChargeForDeliveryParams;
import com.equivalentaccess.features.economy.domain.usecases.ChargeForDeliveryUseCase;
import com.equivalentaccess.features.economy.domain.usecases.RunVerifiedCommandsParams;
import com.equivalentaccess.features.economy.domain.usecases.RunVerifiedCommandsUseCase;
import java.util.Optional;

/**
 * Buys one entry. Nothing is delivered unless the player was charged, and the charge is returned
 * when a command fails, so nobody pays for something they did not get.
 */
public final class BuyShopEntryUseCase {
    /** The pack's shops. */
    private final ShopRepository shops;

    /** Sells from {@code shops}. */
    public BuyShopEntryUseCase(ShopRepository shops) {
        this.shops = shops;
    }

    /** Buys the entry, or says why not. An unknown entry has no entry in the result. */
    public BuyShopEntryResult execute(BuyShopEntryParams params) {
        Optional<ShopEntity> shop = shops.find(params.shopId());
        Optional<ShopEntryEntity> entry = shop.flatMap(s -> s.entry(params.entryId()));
        if (shop.isEmpty() || entry.isEmpty()) {
            return new BuyShopEntryResult(
                    Optional.empty(), Failure.of(Enums.FailureReason.NOT_FOUND));
        }
        return new BuyShopEntryResult(entry, buy(params, shop.get(), entry.get()));
    }

    /** Checks, charges and delivers one entry. */
    private static Optional<Failure> buy(
            BuyShopEntryParams params, ShopEntity shop, ShopEntryEntity entry) {
        if (!params.goods().exists(entry)) return Failure.of(Enums.FailureReason.BROKEN);
        FactGateway facts = params.facts().apply(shop);
        long price = entry.price().of(facts);
        if (!RequirementsCalculator.firstUnmet(entry.requires(), facts).isEmpty()) {
            return Failure.of(Enums.FailureReason.LOCKED);
        }
        int bought = params.records().bought(shop.id(), entry.id());
        if (entry.limit() > 0 && bought >= entry.limit()) {
            return Failure.of(Enums.FailureReason.LIMIT_REACHED);
        }
        String what = "Shop '" + shop.id() + "' entry '" + entry.id() + "'";
        Optional<Failure> failure =
                new ChargeForDeliveryUseCase()
                        .execute(
                                new ChargeForDeliveryParams(
                                        what,
                                        price,
                                        params.wallet(),
                                        () -> deliver(params, shop, entry, what)));
        if (failure.isEmpty() && entry.limit() > 0) {
            params.records().record(shop.id(), entry.id());
        }
        return failure;
    }

    /** Hands over the stack, or runs the commands and checks they took. */
    private static Optional<Failure> deliver(
            BuyShopEntryParams params, ShopEntity shop, ShopEntryEntity entry, String what) {
        if (!entry.runsCommands()) {
            params.goods().give(entry);
            return Optional.empty();
        }
        return new RunVerifiedCommandsUseCase()
                .execute(
                        new RunVerifiedCommandsParams(
                                what,
                                entry.commands(),
                                entry.verify(),
                                params.commands(),
                                () -> params.freshFacts().apply(shop)));
    }
}
