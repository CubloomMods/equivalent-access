package com.equivalentaccess.features.summon.integration;

import com.equivalentaccess.core.constants.BestiaryConstants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.summon.domain.LootRule;
import com.equivalentaccess.features.summon.domain.SummonRules;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

/**
 * Lets what a sigil summoned die without dropping anything, or with some drops thinned out, as its
 * creature settings say. Runs last, after other mods added their drops.
 */
final class SummonedLoot {
    private final SummonRules rules;

    /** Follows {@code rules}. */
    SummonedLoot(SummonRules rules) {
        this.rules = rules;
    }

    /** Cancels or thins the drops of a summoned creature. */
    void onDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (!SummonMark.isOn(entity)) return;
        LootRule rule = rules.loot(idOf(entity));
        if (rule.mode() == Enums.LootMode.NONE) {
            event.setCanceled(true);
            return;
        }
        Set<String> own = ownLoot(entity, rule);
        event.getDrops()
                .removeIf(drop -> {
                    String itemId = idOf(drop.getItem().getItem());
                    return !rule.counts(itemId, own)
                            || entity.getRandom().nextDouble() >= rule.keepChance(itemId);
                });
    }

    /** What the creature's own loot can give, when only counted drops may appear. */
    private static Set<String> ownLoot(LivingEntity entity, LootRule rule) {
        Set<String> items = new HashSet<>();
        if (rule.priced().isEmpty() || !(entity.level() instanceof ServerLevel level)) return items;
        LootRolls rolls = new LootRolls(level, entity);
        for (int i = 0; i < BestiaryConstants.OWN_ROLLS; i++) {
            rolls.roll(entity.getRandom()).forEach(stack -> items.add(idOf(stack.getItem())));
        }
        return items;
    }

    private static String idOf(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    /** Drops no experience when summons drop nothing. */
    void onExperience(LivingExperienceDropEvent event) {
        if (SummonMark.isOn(event.getEntity())
                && rules.loot(idOf(event.getEntity())).mode() == Enums.LootMode.NONE) {
            event.setDroppedExperience(0);
        }
    }

    private static String idOf(LivingEntity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
    }
}
