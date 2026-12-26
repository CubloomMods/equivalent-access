package com.equivalentaccess.features.bestiary.sigil.game.handlers;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.sigil.domain.entities.LootRuleEntity;
import com.equivalentaccess.features.bestiary.sigil.domain.repositories.SummonRulesRepository;
import com.equivalentaccess.features.bestiary.sigil.game.services.CarriedItemsService;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

/**
 * Lets what a sigil summoned die without dropping anything, or with some drops thinned out, as its
 * creature settings say. Runs last, after other mods added their drops.
 */
public final class SummonedLootHandler {
    /** What the settings say each creature leaves. */
    private final SummonRulesRepository rules;

    /** Follows {@code rules}. */
    public SummonedLootHandler(SummonRulesRepository rules) {
        this.rules = rules;
    }

    /** Cancels or thins what the death of a summoned creature made; carried items stay. */
    public void onDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (!SummonMarkHandler.isOn(entity)) return;
        LootRuleEntity rule = rules.loot(idOf(entity));
        CarriedItemsService carried = CarriedItemsService.noted(entity);
        event.getDrops()
                .removeIf(drop ->
                        !rule.keeps(
                                carried.take(drop.getItem()),
                                idOf(drop.getItem().getItem()),
                                entity.getRandom().nextDouble()));
        // nothing was carried: cancel, so that no later listener adds to a summon that drops
        // nothing
        if (rule.mode() == Enums.LootMode.NONE && event.getDrops().isEmpty()) {
            event.setCanceled(true);
        }
    }

    /** The id of an item. */
    private static String idOf(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    /** Drops no experience when summons drop nothing. */
    public void onExperience(LivingExperienceDropEvent event) {
        if (SummonMarkHandler.isOn(event.getEntity())
                && rules.loot(idOf(event.getEntity())).mode() == Enums.LootMode.NONE) {
            event.setDroppedExperience(0);
        }
    }

    /** The id of a creature's type. */
    private static String idOf(LivingEntity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
    }
}
