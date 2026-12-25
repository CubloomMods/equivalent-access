package com.equivalentaccess.features.summon.integration;

import com.equivalentaccess.core.constants.SummonConstants;
import com.equivalentaccess.features.summon.data.JsonSummonSettingsRepository;
import com.equivalentaccess.features.summon.data.SummonSettingsModel;
import com.equivalentaccess.features.summon.domain.SummonSettingsRepository;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.equivalentaccess.shared.platform.ModPaths;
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

    static final SummonSettingsRepository SETTINGS =
            new JsonSummonSettingsRepository(
                    new ReloadingConfig<>(
                            new JsonFileSource<>(
                                    ModPaths.config("summon.json"),
                                    SummonConstants.SAMPLE,
                                    SummonSettingsModel::fromJson),
                            SummonSettingsModel::toEntity,
                            SummonSettingsModel.fromJson(new com.google.gson.JsonObject())
                                    .toEntity(),
                            System::currentTimeMillis));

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
        spawned.getPersistentData().putBoolean(SummonConstants.SUMMONED_TAG, true);
        return Optional.empty();
    }
}
