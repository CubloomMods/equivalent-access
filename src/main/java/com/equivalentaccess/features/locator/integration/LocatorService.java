package com.equivalentaccess.features.locator.integration;

import com.equivalentaccess.core.constants.LocatorConstants;
import com.equivalentaccess.features.locator.data.JsonLocatorSettingsRepository;
import com.equivalentaccess.features.locator.data.LocatorSettingsModel;
import com.equivalentaccess.features.locator.domain.LocatorSettings;
import com.equivalentaccess.features.locator.domain.LocatorSettingsRepository;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.equivalentaccess.shared.platform.ModPaths;
import com.equivalentaccess.shared.platform.ProjectEBridge;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * Finds the nearest structure (or structure tag, written "#ns:tag") and reports direction and
 * distance.
 */
final class LocatorService {
    private static final LocatorSettingsRepository SETTINGS =
            new JsonLocatorSettingsRepository(
                    new ReloadingConfig<>(
                            new JsonFileSource<>(
                                    ModPaths.config("locator.json"),
                                    LocatorConstants.SAMPLE,
                                    LocatorSettingsModel::fromJson),
                            LocatorSettingsModel::toEntity,
                            LocatorSettingsModel.fromJson(new com.google.gson.JsonObject())
                                    .toEntity(),
                            System::currentTimeMillis));
    private static final String[] DIRECTIONS = {
        "south", "south-west", "west", "north-west", "north", "north-east", "east", "south-east"
    };

    /** Returns the message to show, and whether the search succeeded. */
    Result locate(ServerPlayer player, String target) {
        LocatorSettings settings = SETTINGS.get();
        ServerLevel level = player.serverLevel();
        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        HolderSet<Structure> set = resolve(registry, target);
        if (set == null)
            return new Result(
                    false,
                    Component.translatable("message.equivalent_access.locate_unknown", target));

        Pair<BlockPos, Holder<Structure>> found =
                level.getChunkSource()
                        .getGenerator()
                        .findNearestMapStructure(
                                level,
                                set,
                                player.blockPosition(),
                                settings.searchRadiusChunks(),
                                false);
        if (found == null)
            return new Result(
                    false, Component.translatable("message.equivalent_access.locate_none"));
        if (!ProjectEBridge.tryRemoveEmc(player, settings.emcCost())) {
            return new Result(
                    false,
                    Component.translatable(
                            "message.equivalent_access.locate_cost", settings.emcCost()));
        }
        BlockPos pos = found.getFirst();
        double dx = pos.getX() - player.getX(), dz = pos.getZ() - player.getZ();
        int distance = (int) Math.round(Math.sqrt(dx * dx + dz * dz));
        String dir =
                DIRECTIONS[
                        (int)
                                Math.floorMod(
                                        Math.round(Math.toDegrees(Math.atan2(-dx, dz)) / 45.0), 8)];
        return new Result(
                true,
                Component.translatable(
                        "message.equivalent_access.locate_found",
                        prettyName(target),
                        distance,
                        Component.translatable("direction.equivalent_access." + dir),
                        pos.getX(),
                        pos.getZ()));
    }

    static String prettyName(String target) {
        String t = target.startsWith("#") ? target.substring(1) : target;
        String path = t.substring(t.indexOf(':') + 1);
        path = path.substring(path.lastIndexOf('/') + 1).replace('_', ' ');
        return path.isEmpty() ? path : Character.toUpperCase(path.charAt(0)) + path.substring(1);
    }

    private static HolderSet<Structure> resolve(Registry<Structure> registry, String target) {
        boolean tag = target.startsWith("#");
        ResourceLocation id = ResourceLocation.tryParse(tag ? target.substring(1) : target);
        if (id == null) return null;
        if (tag) {
            Optional<HolderSet.Named<Structure>> named =
                    registry.getTag(TagKey.create(Registries.STRUCTURE, id));
            return named.orElse(null);
        }
        return registry.getHolder(ResourceKey.create(Registries.STRUCTURE, id))
                .map(HolderSet::direct)
                .orElse(null);
    }

    record Result(boolean success, Component message) {}
}
