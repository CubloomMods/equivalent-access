package com.equivalentaccess.features.summon.integration;

import com.equivalentaccess.features.summon.domain.SummonSettings;
import com.equivalentaccess.shared.config.ConfigFile;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;

/**
 * Validates and performs a summon at `spot`. Returns an error message on failure, empty on success.
 */
final class SummonService {
    /** Marks what a sigil summoned, in the creature's own saved data, so it survives restarts. */
    static final String SUMMONED_TAG = "equivalent_access_summoned";

    static final ConfigFile<SummonSettings> SETTINGS =
            new ConfigFile<>("summon.json", SummonSettings.SAMPLE, SummonSettings::parse);

    Optional<Component> summon(
            ServerPlayer player, ResourceLocation entityId, BlockPos spot, boolean onTop) {
        if (!SETTINGS.get().allowed().contains(entityId.toString())) {
            return Optional.of(
                    Component.translatable(
                            "message.equivalent_access.summon_not_allowed", entityId.toString()));
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(entityId).orElse(null);
        if (type == null) {
            return Optional.of(
                    Component.translatable(
                            "message.equivalent_access.summon_unknown", entityId.toString()));
        }
        ServerLevel level = player.serverLevel();
        if (level.getDifficulty() == Difficulty.PEACEFUL && !type.getCategory().isFriendly()) {
            return Optional.of(Component.translatable("message.equivalent_access.summon_peaceful"));
        }
        Entity spawned =
                type.spawn(level, null, player, spot, MobSpawnType.MOB_SUMMONED, true, onTop);
        if (spawned == null) {
            return Optional.of(Component.translatable("message.equivalent_access.summon_failed"));
        }
        spawned.getPersistentData().putBoolean(SUMMONED_TAG, true);
        return Optional.empty();
    }
}
