package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.core.constants.BestiaryConstants;
import com.equivalentaccess.features.bestiary.domain.BestiaryRepository;
import com.equivalentaccess.features.bestiary.domain.CreatureSettings;
import com.equivalentaccess.features.bestiary.domain.DropSurvey;
import com.equivalentaccess.features.bestiary.domain.SigilOffer;
import com.equivalentaccess.features.bestiary.domain.SigilPrice;
import com.equivalentaccess.features.value.domain.PriceList;
import com.equivalentaccess.shared.money.Copper;
import java.util.HashMap;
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
    private final BestiaryRepository repository;
    private final PriceList prices;
    private final LootSurveys surveys = new LootSurveys();

    SigilOffers(BestiaryRepository repository, PriceList prices) {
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
                settings.sigil() ? settings.price().orElse(BestiaryConstants.PRICE_PENDING) : 0;
        return new SigilOffer(price, Map.of(), Map.of());
    }

    /** The price and drop chances; no price without a sigil or without knowing the drops. */
    SigilOffer offer(String entityId) {
        CreatureSettings settings = settings(entityId);
        Optional<DropSurvey> survey = survey(entityId);
        if (survey.isEmpty()) {
            return new SigilOffer(settings.price().orElse(0L), Map.of(), Map.of());
        }
        Map<String, Double> shares = new HashMap<>(survey.get().shares());
        Map<String, Double> counts = new HashMap<>(survey.get().counts());
        settings.codeDrops().forEach(item -> shares.put(item, 1.0));
        settings.codeDrops().forEach(item -> counts.put(item, 1.0));
        settings.trophy().ifPresent(item -> shares.put(item, 1.0));
        settings.trophy().ifPresent(item -> counts.put(item, 1.0));
        long price =
                settings.sigil()
                        ? SigilPrice.of(
                                entityId,
                                settings,
                                survey.get(),
                                this::saleValue,
                                repository.rules())
                        : 0;
        return new SigilOffer(price, shares, counts);
    }

    /** What selling one of an item pays in whole copper; empty for an item without value. */
    Optional<Long> sells(String item) {
        return prices.hasValue(item) ? Optional.of(prices.sellPrice(item, 0, 0)) : Optional.empty();
    }

    private Optional<Double> saleValue(String item) {
        if (!prices.hasValue(item)) return Optional.empty();
        Copper value = prices.sellValue(item, 0, 0);
        return Optional.of(value.numerator().doubleValue() / value.denominator().doubleValue());
    }
}
