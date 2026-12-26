package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.domain.BestiaryRepository;
import com.equivalentaccess.features.bestiary.domain.CreatureSettings;
import com.equivalentaccess.features.bestiary.domain.DropSurvey;
import com.equivalentaccess.features.bestiary.domain.SigilOffer;
import com.equivalentaccess.features.bestiary.domain.SigilPrice;
import com.equivalentaccess.features.economy.money.domain.entities.CopperEntity;
import com.equivalentaccess.features.economy.value.domain.services.PriceListService;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** Each creature's settings, drops and price, by the current rules and item values. */
final class SigilOffers {
    /** The pack's rules and creature files. */
    private final BestiaryRepository repository;

    /** What items sell for. */
    private final PriceListService prices;

    /** What each creature drops, learned once. */
    private final LootSurveys surveys = new LootSurveys();

    /** Offers from these rules and prices. */
    SigilOffers(BestiaryRepository repository, PriceListService prices) {
        this.repository = repository;
        this.prices = prices;
    }

    /** The settings of one creature. */
    CreatureSettings settings(String entityId) {
        boolean tagged =
                BuiltInRegistries.ENTITY_TYPE
                        .getOptional(ResourceLocation.tryParse(entityId))
                        .map(SigilOffers::isBoss)
                        .orElse(false);
        return repository.rules().resolve(entityId, tagged, repository.override(entityId));
    }

    /** Whether the game's data tags the type as a boss. */
    private static boolean isBoss(EntityType<?> type) {
        return type.is(Tags.EntityTypes.BOSSES);
    }

    /** Forgets what creatures drop, after the game's data was reloaded. */
    void reload() {
        surveys.clear();
    }

    /** What the creature's loot gives; empty outside a running server or when it fails. */
    Optional<DropSurvey> survey(String entityId) {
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
    SigilOffer pending(String entityId) {
        CreatureSettings settings = settings(entityId);
        long price =
                settings.sigil() ? settings.price().orElse(Constants.Bestiary.PRICE_PENDING) : 0;
        return new SigilOffer(price, Map.of(), Map.of());
    }

    /** The price and drop chances; no price without a sigil or without knowing the drops. */
    SigilOffer offer(String entityId) {
        CreatureSettings settings = settings(entityId);
        Optional<DropSurvey> survey = survey(entityId);
        if (survey.isEmpty()) {
            return new SigilOffer(settings.price().orElse(0L), Map.of(), Map.of());
        }
        DropSurvey dropped = SigilPrice.dropped(settings, survey.get());
        long price =
                settings.sigil()
                        ? SigilPrice.of(
                                entityId,
                                settings,
                                survey.get(),
                                this::saleValue,
                                repository.rules())
                        : 0;
        return new SigilOffer(price, dropped.shares(), dropped.counts());
    }

    /** What selling one of an item pays in whole copper; empty for an item without value. */
    Optional<Long> sells(String item) {
        return prices.hasValue(item) ? Optional.of(prices.sellPrice(item, 0, 0)) : Optional.empty();
    }

    /** What selling one item pays in copper, fractions included; empty without a value. */
    private Optional<Double> saleValue(String item) {
        if (!prices.hasValue(item)) return Optional.empty();
        CopperEntity value = prices.sellValue(item, 0, 0);
        return Optional.of(value.numerator().doubleValue() / value.denominator().doubleValue());
    }
}
