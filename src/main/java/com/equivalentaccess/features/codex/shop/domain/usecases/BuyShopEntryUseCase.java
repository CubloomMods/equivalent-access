package com.equivalentaccess.features.codex.shop.domain.usecases;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.CommandFailedException;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntity;
import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntryEntity;
import com.equivalentaccess.features.codex.shop.domain.repositories.ShopRepository;
import com.equivalentaccess.features.economy.account.domain.gateways.WalletGateway;
import com.equivalentaccess.features.economy.condition.domain.calculators.RequirementsCalculator;
import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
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
        if (!params.wallet().tryCharge(price)) return Failure.of(Enums.FailureReason.CANNOT_AFFORD);
        Optional<Failure> failure;
        try {
            failure = deliver(params, shop, entry);
        } catch (RuntimeException ex) {
            // Commands and saved data belong to other mods: their error fails the purchase.
            Constants.Mod.LOG.error("Shop '{}' entry '{}' failed", shop.id(), entry.id(), ex);
            failure = Failure.of(Enums.FailureReason.COMMAND_FAILED);
        }
        if (failure.isPresent()) {
            return refund(params.wallet(), price, shop, entry)
                    ? failure
                    : Failure.of(Enums.FailureReason.REFUND_FAILED);
        }
        if (entry.limit() > 0) {
            params.records().record(shop.id(), entry.id());
        }
        return failure;
    }

    // A wallet can refuse a refund, and the player is then told that the coins did not come back.
    /** Gives the price back after a failed delivery; false when that failed too. */
    private static boolean refund(
            WalletGateway wallet, long price, ShopEntity shop, ShopEntryEntity entry) {
        if (wallet.add(price)) {
            Constants.Mod.LOG.info(
                    "Shop '{}' entry '{}': {} coins refunded", shop.id(), entry.id(), price);
            return true;
        }
        Constants.Mod.LOG.error(
                "Shop '{}' entry '{}': the refund of {} coins was refused, the player did not get it back",
                shop.id(),
                entry.id(),
                price);
        return false;
    }

    /** Hands over the stack, or runs the commands and checks they took. */
    private static Optional<Failure> deliver(
            BuyShopEntryParams params, ShopEntity shop, ShopEntryEntity entry) {
        if (!entry.runsCommands()) {
            params.goods().give(entry);
            return Optional.empty();
        }
        try {
            for (String command : entry.commands()) params.commands().run(command);
        } catch (CommandFailedException ex) {
            Constants.Mod.LOG.warn(
                    "Shop '{}' entry '{}': {}", shop.id(), entry.id(), ex.getMessage());
            return Failure.of(Enums.FailureReason.COMMAND_FAILED);
        }
        FactGateway after = params.freshFacts().apply(shop);
        if (RequirementsCalculator.firstUnmet(entry.verify(), after).isEmpty())
            return Optional.empty();
        Constants.Mod.LOG.warn(
                "Shop '{}' entry '{}': the commands ran but the player's data does not show the result",
                shop.id(),
                entry.id());
        return Failure.of(Enums.FailureReason.VERIFY_FAILED);
    }
}
