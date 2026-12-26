package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.core.constants.BestiaryConstants;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.bestiary.domain.DropSurvey;
import com.equivalentaccess.features.summon.integration.LootRolls;
import com.equivalentaccess.features.summon.integration.SummonedShape;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Learns what each creature drops, once until the data is reloaded. The same creature always rolls
 * the same numbers, so that its price does not move between restarts.
 */
final class LootSurveys {
    // One entry per creature asked about, so no more than the game has creatures.
    /** What each creature drops, or empty when it could not be learned. */
    private final Map<String, Optional<DropSurvey>> surveys = new HashMap<>();

    /** Forgets what was learned. */
    void clear() {
        surveys.clear();
    }

    /** Whether the creature was looked at already. */
    boolean has(String entityId) {
        return surveys.containsKey(entityId);
    }

    /** What the creature drops; empty when another mod's error keeps it from being learned. */
    Optional<DropSurvey> of(ServerLevel level, String entityId) {
        return surveys.computeIfAbsent(entityId, id -> survey(level, id));
    }

    /** Rolls a creature's loot many times with numbers fixed by its id. */
    private static Optional<DropSurvey> survey(ServerLevel level, String entityId) {
        try {
            var type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(entityId));
            if (type.isEmpty() || !(type.get().create(level) instanceof LivingEntity entity)) {
                return Optional.empty();
            }
            BlockPos spawn = level.getSharedSpawnPos();
            SummonedShape.size(entity);
            entity.moveTo(spawn.getX(), spawn.getY(), spawn.getZ(), 0, 0);
            LootRolls rolls = new LootRolls(level, entity);
            RandomSource random = RandomSource.create(entityId.hashCode());
            Map<String, Double> counts = new HashMap<>();
            Map<String, Double> shares = new HashMap<>();
            double each = 1.0 / BestiaryConstants.SURVEY_ROLLS;
            for (int i = 0; i < BestiaryConstants.SURVEY_ROLLS; i++) {
                Set<String> given = new HashSet<>();
                for (ItemStack stack : rolls.roll(random)) {
                    if (stack.isEmpty()) continue;
                    String item = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                    counts.merge(item, stack.getCount() * each, Double::sum);
                    given.add(item);
                }
                given.forEach(item -> shares.merge(item, each, Double::sum));
            }
            return Optional.of(new DropSurvey(counts, shares));
        } catch (RuntimeException ex) {
            // Another mod's creature or loot: its error costs its sigil, not the server.
            ModConstants.LOG.error("Could not learn what {} drops", entityId, ex);
            return Optional.empty();
        }
    }
}
