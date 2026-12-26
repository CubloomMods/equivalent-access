package com.equivalentaccess.features.bestiary.game.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.domain.entities.DropSurveyEntity;
import com.equivalentaccess.features.bestiary.sigil.game.services.LootRollsService;
import com.equivalentaccess.features.bestiary.sigil.game.services.SummonedShapeService;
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
final class LootSurveysService {
    // One entry per creature asked about, so no more than the game has creatures.
    /** What each creature drops, or empty when it could not be learned. */
    private final Map<String, Optional<DropSurveyEntity>> surveys = new HashMap<>();

    /** Forgets what was learned. */
    void clear() {
        surveys.clear();
    }

    /** Whether the creature was looked at already. */
    boolean has(String entityId) {
        return surveys.containsKey(entityId);
    }

    /** What the creature drops; empty when another mod's error keeps it from being learned. */
    Optional<DropSurveyEntity> of(ServerLevel level, String entityId) {
        return surveys.computeIfAbsent(entityId, id -> survey(level, id));
    }

    /** Rolls a creature's loot many times with numbers fixed by its id. */
    private static Optional<DropSurveyEntity> survey(ServerLevel level, String entityId) {
        try {
            var type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(entityId));
            if (type.isEmpty() || !(type.get().create(level) instanceof LivingEntity entity)) {
                return Optional.empty();
            }
            BlockPos spawn = level.getSharedSpawnPos();
            SummonedShapeService.size(entity);
            entity.moveTo(spawn.getX(), spawn.getY(), spawn.getZ(), 0, 0);
            LootRollsService rolls = new LootRollsService(level, entity);
            RandomSource random = RandomSource.create(entityId.hashCode());
            Map<String, Double> counts = new HashMap<>();
            Map<String, Double> shares = new HashMap<>();
            double each = 1.0 / Constants.Bestiary.SURVEY_ROLLS;
            for (int i = 0; i < Constants.Bestiary.SURVEY_ROLLS; i++) {
                Set<String> given = new HashSet<>();
                for (ItemStack stack : rolls.roll(random)) {
                    if (stack.isEmpty()) continue;
                    String item = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                    counts.merge(item, stack.getCount() * each, Double::sum);
                    given.add(item);
                }
                given.forEach(item -> shares.merge(item, each, Double::sum));
            }
            return Optional.of(new DropSurveyEntity(counts, shares));
        } catch (RuntimeException ex) {
            // Another mod's creature or loot: its error costs its sigil, not the server.
            Constants.Mod.LOG.error("Could not learn what {} drops", entityId, ex);
            return Optional.empty();
        }
    }
}
