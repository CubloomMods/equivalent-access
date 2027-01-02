package com.equivalentaccess.features.bestiary.game.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.domain.calculators.SigilPriceCalculator;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureSettingsEntity;
import com.equivalentaccess.features.bestiary.domain.entities.DropSurveyEntity;
import com.equivalentaccess.features.bestiary.domain.entities.SigilOfferEntity;
import com.equivalentaccess.features.bestiary.domain.repositories.BestiaryRepository;
import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntSupplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** Each creature's settings, drops and price, by the current rules and item values. */
public final class SigilOffersService {
    /** The pack's rules and creature files. */
    private final BestiaryRepository repository;

    /** What items sell for. */
    private final PriceListService prices;

    /** What each creature drops, learned once. */
    private final LootSurveysService surveys = new LootSurveysService();

    /** Prices at the sale percentage that sigils are priced by. */
    private final PriceListService standardPrices;

    /** The world's sigil price, in percent. */
    private final IntSupplier sigilPrice;

    /** Offers from these rules and prices. */
    public SigilOffersService(
            BestiaryRepository repository,
            PriceListService prices,
            PriceListService standardPrices,
            IntSupplier sigilPrice) {
        this.repository = repository;
        this.prices = prices;
        this.standardPrices = standardPrices;
        this.sigilPrice = sigilPrice;
    }

    /** The settings of one creature. */
    public CreatureSettingsEntity settings(String entityId) {
        boolean tagged =
                BuiltInRegistries.ENTITY_TYPE
                        .getOptional(ResourceLocation.tryParse(entityId))
                        .map(SigilOffersService::isBoss)
                        .orElse(false);
        return repository.rules().resolve(entityId, tagged, repository.override(entityId));
    }

    /** Whether the game's data tags the type as a boss. */
    private static boolean isBoss(EntityType<?> type) {
        return type.is(Tags.EntityTypes.BOSSES);
    }

    /** Forgets what creatures drop, after the game's data was reloaded. */
    public void reload() {
        surveys.clear();
    }

    /** What the creature's loot gives; empty outside a running server or when it fails. */
    Optional<DropSurveyEntity> survey(String entityId) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return Optional.empty();
        ServerLevel level = server.overworld();
        return surveys.of(level, entityId);
    }

    /** Whether the creature's drops are known already, so that asking costs nothing. */
    boolean learned(String entityId) {
        return surveys.has(entityId);
    }

    /** What can be said of a creature before its drops are learned. */
    SigilOfferEntity pending(String entityId) {
        CreatureSettingsEntity settings = settings(entityId);
        long price =
                settings.sigil()
                        ? settings.price()
                                .map(this::scaled)
                                .orElse(Constants.Bestiary.PRICE_PENDING)
                        : 0;
        return new SigilOfferEntity(price, Map.of(), Map.of());
    }

    /** The price and drop chances; no price without a sigil or without knowing the drops. */
    public SigilOfferEntity offer(String entityId) {
        CreatureSettingsEntity settings = settings(entityId);
        Optional<DropSurveyEntity> survey = survey(entityId);
        if (survey.isEmpty()) {
            long fixed = settings.sigil() ? settings.price().orElse(0L) : 0;
            return new SigilOfferEntity(scaled(fixed), Map.of(), Map.of());
        }
        DropSurveyEntity dropped = SigilPriceCalculator.dropped(settings, survey.get());
        long price =
                settings.sigil()
                        ? SigilPriceCalculator.of(
                                entityId,
                                settings,
                                survey.get(),
                                this::saleValue,
                                repository.rules())
                        : 0;
        return new SigilOfferEntity(scaled(price), dropped.shares(), dropped.counts());
    }

    /** The world's sigil price, in percent, for whoever has to notice a change. */
    int percent() {
        return sigilPrice.getAsInt();
    }

    /** The price at the world's percentage. */
    private long scaled(long price) {
        return SigilPriceCalculator.scaled(price, sigilPrice.getAsInt());
    }

    /**
     * What selling one of an item pays, rounded to a whole number; empty for an item without value.
     */
    Optional<Long> sells(String item) {
        return prices.hasValue(item) ? Optional.of(prices.sellPrice(item, 0, 0)) : Optional.empty();
    }

    /** What selling one item pays, fractions included; empty without a value. */
    private Optional<Double> saleValue(String item) {
        if (!standardPrices.hasValue(item)) return Optional.empty();
        AmountEntity value = standardPrices.sellValue(item, 0, 0);
        return Optional.of(value.numerator().doubleValue() / value.denominator().doubleValue());
    }
}
